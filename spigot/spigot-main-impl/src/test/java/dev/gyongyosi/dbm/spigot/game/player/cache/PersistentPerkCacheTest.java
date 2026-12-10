package dev.gyongyosi.dbm.spigot.game.player.cache;

import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class PersistentPerkCacheTest {
    @TempDir
    Path directory;

    @Test
    void coalescesPendingUpdatesAndCopiesCallerSelections() {
        var file = directory.resolve("perk-cache.yml");
        var player = UUID.randomUUID();
        var other = UUID.randomUUID();
        var cache = new ControlledCache(file, Duration.ofDays(1), attempt -> {});

        try (cache) {
            for (int i = 0; i < 50; i++) {
                cache.setLastUsedPerks(player, List.of(i % 2 == 0 ? FirstPerk.class : SecondPerk.class));
            }
            var selection = new ArrayList<Class<? extends PerkCore>>(List.of(FirstPerk.class));
            cache.setLastUsedPerks(other, selection);
            selection.clear();
            assertEquals(List.of(FirstPerk.class), cache.getLastUsedPerks(other));
            assertEquals(0, cache.attempts.get());
        }

        assertEquals(1, cache.attempts.get());
        assertSaved(file, player, SecondPerk.class);
        assertSaved(file, other, FirstPerk.class);
    }

    @Test
    void writesOneFollowUpForUpdatesDuringAnActiveWrite() throws Exception {
        var file = directory.resolve("perk-cache.yml");
        var player = UUID.randomUUID();
        var enteredWrite = new CountDownLatch(1);
        var releaseWrite = new CountDownLatch(1);
        var cache = new ControlledCache(file, Duration.ZERO, attempt -> {
            if (attempt == 1) {
                enteredWrite.countDown();
                await(releaseWrite);
            }
        });

        try (cache) {
            cache.setLastUsedPerks(player, List.of(FirstPerk.class));
            try {
                await(enteredWrite);
                for (int i = 0; i < 50; i++) {
                    cache.setLastUsedPerks(player, List.of(i % 2 == 0 ? FirstPerk.class : SecondPerk.class));
                }
                assertEquals(List.of(SecondPerk.class), cache.getLastUsedPerks(player));
                assertEquals(1, cache.attempts.get());
            } finally {
                releaseWrite.countDown();
            }
            await(cache.twoWritesCompleted);
            assertSaved(file, player, SecondPerk.class);
        }

        assertEquals(2, cache.attempts.get());
    }

    @Test
    void shutdownFencesUpdatesAndWaitsForFinalWriteEvenIfInterrupted() throws Exception {
        var file = directory.resolve("perk-cache.yml");
        var player = UUID.randomUUID();
        var enteredWrite = new CountDownLatch(1);
        var releaseWrite = new CountDownLatch(1);
        var cache = new ControlledCache(file, Duration.ZERO, attempt -> {
            if (attempt == 1) {
                enteredWrite.countDown();
                await(releaseWrite);
            }
        });

        try (cache) {
            cache.setLastUsedPerks(player, List.of(FirstPerk.class));
            FutureTask<Boolean> close = new FutureTask<>(() -> {
                cache.close();
                return Thread.currentThread().isInterrupted();
            });
            Thread closer = Thread.ofPlatform().daemon().unstarted(close);
            try {
                await(enteredWrite);
                cache.setLastUsedPerks(player, List.of(SecondPerk.class));
                closer.start();
                awaitWaiting(closer);
                assertThrows(IllegalStateException.class, () -> cache.setLastUsedPerks(player, List.of()));
                closer.interrupt();
                assertFalse(close.isDone());
            } finally {
                releaseWrite.countDown();
            }
            assertTrue(close.get(5, TimeUnit.SECONDS));
            assertSaved(file, player, SecondPerk.class);
        }

        assertEquals(2, cache.attempts.get());
    }

    @Test
    void failedReplacementPreservesOldYamlAndFinalSaveRetries() throws Exception {
        var file = directory.resolve("perk-cache.yml");
        var player = UUID.randomUUID();
        var missing = UUID.randomUUID();
        var yaml = new YamlConfiguration();
        yaml.set(player.toString(), List.of(FirstPerk.class.getName()));
        yaml.set(missing.toString(), List.of("another.plugin.UnavailablePerk"));
        yaml.save(file.toFile());
        var previous = Files.readString(file);

        try (var cache = new ControlledCache(file, Duration.ofDays(1), attempt -> {
            if (attempt == 1) {
                throw new IOException("Replacement failed");
            }
        })) {
            assertEquals(List.of(FirstPerk.class), cache.getLastUsedPerks(player));
            cache.setLastUsedPerks(player, List.of(SecondPerk.class));
            assertThrows(UncheckedIOException.class, cache::flush);
            assertEquals(previous, Files.readString(file));
            try (var files = Files.list(directory)) {
                assertEquals(List.of(file), files.toList());
            }
        }

        assertSaved(file, player, SecondPerk.class);
        assertEquals(List.of("another.plugin.UnavailablePerk"),
                YamlConfiguration.loadConfiguration(file.toFile()).getStringList(missing.toString()));
    }

    @Test
    void shutdownReportsPermanentSaveFailureAndCanBeCalledAgain() throws IOException {
        var file = directory.resolve("perk-cache.yml");
        var player = UUID.randomUUID();
        var yaml = new YamlConfiguration();
        yaml.set(player.toString(), List.of(FirstPerk.class.getName()));
        yaml.save(file.toFile());
        var cache = new ControlledCache(file, Duration.ofDays(1), attempt -> {
            throw new IOException("Replacement failed");
        });
        cache.setLastUsedPerks(player, List.of(SecondPerk.class));

        assertThrows(UncheckedIOException.class, cache::close);
        assertThrows(UncheckedIOException.class, cache::close);
        assertEquals(1, cache.attempts.get());
        assertSaved(file, player, FirstPerk.class);
    }

    private static void assertSaved(Path file, UUID player, Class<? extends PerkCore> perk) {
        assertEquals(List.of(perk.getName()),
                YamlConfiguration.loadConfiguration(file.toFile()).getStringList(player.toString()));
    }

    private static void await(CountDownLatch latch) throws IOException {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IOException("Timed out waiting for the test writer");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting for the test writer", e);
        }
    }

    private static void awaitWaiting(Thread thread) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (thread.getState() != Thread.State.WAITING && System.nanoTime() < deadline) {
            Thread.sleep(1);
        }
        assertEquals(Thread.State.WAITING, thread.getState());
    }

    @FunctionalInterface
    private interface ReplacementHook {
        void beforeReplace(int attempt) throws IOException;
    }

    private static class ControlledCache extends PersistentPerkCache {
        private final AtomicInteger attempts = new AtomicInteger();
        private final CountDownLatch twoWritesCompleted = new CountDownLatch(2);
        private final ReplacementHook hook;

        ControlledCache(Path file, Duration delay, ReplacementHook hook) {
            super(Logger.getAnonymousLogger(), file, delay);
            this.hook = hook;
        }

        @Override
        void replaceFile(Path temporaryFile) throws IOException {
            hook.beforeReplace(attempts.incrementAndGet());
            super.replaceFile(temporaryFile);
            twoWritesCompleted.countDown();
        }
    }

    public static class FirstPerk implements PerkCore {}

    public static class SecondPerk implements PerkCore {}
}
