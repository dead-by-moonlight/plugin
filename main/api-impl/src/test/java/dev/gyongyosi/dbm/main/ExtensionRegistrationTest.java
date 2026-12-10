package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.extension.ExtensionBuilder;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.main.test.TestPerkCache;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class ExtensionRegistrationTest {
    @TestFactory
    Stream<DynamicTest> registrationInBothLoadingModes() {
        return Arrays.stream(LoadingMode.values()).flatMap(mode -> Stream.of(
                DynamicTest.dynamicTest(mode + " publishes one winner for a duplicate core", () -> duplicateCore(mode)),
                DynamicTest.dynamicTest(mode + " drains admitted registrations when finalized", () -> finalization(mode)),
                DynamicTest.dynamicTest(mode + " isolates configs, listeners and translations", () -> isolation(mode))
        ));
    }

    private static void duplicateCore(LoadingMode mode) throws Exception {
        var api = mode.newApi();
        var arrived = new CountDownLatch(2);
        var release = new CountDownLatch(1);
        var first = extension("first", () -> awaitRegistrationGate(arrived, release));
        var second = extension("second", () -> awaitRegistrationGate(arrived, release));

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var firstRegistration = executor.submit(() -> api.registerExtension(first));
            var secondRegistration = executor.submit(() -> api.registerExtension(second));
            try {
                assertTrue(arrived.await(5, TimeUnit.SECONDS));
                assertTrue(api.getComponents().isEmpty());
                assertTrue(api.getConfigsOfType(GameComponentConfig.class).isEmpty());
                assertTrue(api.getLanguageManager().getString("first").isEmpty());
                assertThrows(IllegalArgumentException.class, () -> api.registerExtension(first));
            } finally {
                release.countDown();
            }
            firstRegistration.get(5, TimeUnit.SECONDS);
            secondRegistration.get(5, TimeUnit.SECONDS);
        }

        var winner = api.getExtensionOf(SharedCore.class).orElseThrow();
        var loser = winner == first ? second : first;
        var winningConfig = winner.getConfigsOfType(GameComponentConfig.class).getFirst();
        assertSame(winningConfig, api.getConfigOfCore(SharedCore.class).orElseThrow());
        assertEquals(List.of(SharedCore.class), api.getComponents());
        assertEquals(List.of(winningConfig), api.getRegisteredConfigsOfType(GameComponentConfig.class));
        assertEquals(1, api.getListeners(SharedCore.class).size());
        assertEquals(2, api.getConfigsOfType(GameComponentConfig.class).size());
        var losingConfig = loser.getConfigsOfType(GameComponentConfig.class).getFirst();
        var diagnostic = api.getConfigsOfType(GameComponentConfig.class).stream()
                .filter(config -> config.getConfigName().equals(losingConfig.getConfigName()))
                .findFirst().orElseThrow();
        assertFalse(diagnostic.isEnabled());
        assertTrue(losingConfig.isEnabled());
    }

    private static void finalization(LoadingMode mode) throws Exception {
        var api = mode.newApi();
        var arrived = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var admitted = extension("admitted", () -> awaitRegistrationGate(arrived, release));
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var registration = executor.submit(() -> api.registerExtension(admitted));
            FutureTask<Boolean> finalization = new FutureTask<>(() -> {
                api.setFinalized();
                return Thread.currentThread().isInterrupted();
            });
            Thread finalizer = Thread.ofPlatform().daemon().unstarted(finalization);
            try {
                assertTrue(arrived.await(5, TimeUnit.SECONDS));
                finalizer.start();
                awaitWaiting(finalizer);
                assertThrows(IllegalStateException.class, () -> api.registerExtension(extension("late", () -> {})));
                assertFalse(finalization.isDone());
                finalizer.interrupt();
            } finally {
                release.countDown();
            }
            registration.get(5, TimeUnit.SECONDS);
            assertTrue(finalization.get(5, TimeUnit.SECONDS));
        }
        assertSame(admitted, api.getExtensionOf(SharedCore.class).orElseThrow());
        assertEquals("admitted", api.getLanguageManager().getString("admitted").orElseThrow());
        assertEquals(1, api.getListeners(SharedCore.class).size());
        assertThrows(IllegalStateException.class, () -> api.registerExtension(admitted));
    }

    private static void isolation(LoadingMode mode) {
        var first = mode.newApi();
        var second = mode.newApi();
        var extension = extension("isolated", () -> {});
        first.registerExtension(extension);
        first.setFinalized();

        assertEquals(List.of(SharedCore.class), first.getComponents());
        assertEquals("isolated", first.getLanguageManager().getString("isolated").orElseThrow());
        assertTrue(second.getComponents().isEmpty());
        assertTrue(second.getListeners(SharedCore.class).isEmpty());
        assertTrue(second.getLanguageManager().getString("isolated").isEmpty());

        second.registerExtension(extension);
        second.setFinalized();
        assertSame(extension, second.getExtensionOf(SharedCore.class).orElseThrow());
    }

    private static Extension extension(String name, Runnable onReadLocale) {
        return new ExtensionBuilder(Logger.getAnonymousLogger())
                .setConfig(GameComponentConfig.class, Map.of(name + ".classpath", SharedCore.class.getName()))
                .addLanguageFile(new LanguageFile() {
                    @Override
                    public Locale getLanguage() {
                        onReadLocale.run();
                        return Locale.ENGLISH;
                    }

                    @Override
                    public Optional<String> getString(String path) {
                        return name.equals(path) ? Optional.of(name) : Optional.empty();
                    }
                })
                .build();
    }

    private static void awaitRegistrationGate(CountDownLatch arrived, CountDownLatch release) {
        arrived.countDown();
        try {
            assertTrue(release.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        }
    }

    private static void awaitWaiting(Thread thread) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (thread.getState() != Thread.State.WAITING && System.nanoTime() < deadline) {
            Thread.sleep(1);
        }
        assertEquals(Thread.State.WAITING, thread.getState());
    }

    private enum LoadingMode {
        SINGLE_THREAD, PARALLEL;

        AbstractApi newApi() {
            return this == PARALLEL ? new ParallelApi(null, new TestPerkCache())
                    : new SingleThreadApi(null, new TestPerkCache());
        }
    }

    public static class SharedCore implements GameComponentCore {
        @EventHandler
        public void onEvent(Event event) {}
    }
}
