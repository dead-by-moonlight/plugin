package dev.gyongyosi.dbm.spigot.game.player.cache;

import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.main.game.player.PerkCache;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PersistentPerkCache implements PerkCache {
    private static final Duration WRITE_DELAY = Duration.ofMillis(250);

    private final Logger logger;
    private final Path cacheFile;
    private final ScheduledThreadPoolExecutor writer;
    private final long writeDelayMillis;
    private final Map<UUID, List<String>> perksByPlayer = new LinkedHashMap<>();

    private long revision;
    private long savedRevision;
    private ScheduledFuture<?> scheduledWrite;
    private Future<?> closingWrite;

    public PersistentPerkCache(Logger logger, File cacheFile) {
        this(logger, cacheFile.toPath(), WRITE_DELAY);
    }

    PersistentPerkCache(Logger logger, Path cacheFile, Duration writeDelay) {
        this.logger = logger;
        this.cacheFile = cacheFile.toAbsolutePath();
        this.writeDelayMillis = writeDelay.toMillis();
        load();
        writer = new ScheduledThreadPoolExecutor(1, Thread.ofPlatform().daemon().name("dbm-perk-cache").factory());
        writer.setRemoveOnCancelPolicy(true);
    }

    private void load() {
        if (Files.notExists(cacheFile)) {
            return;
        }
        var yaml = new YamlConfiguration();
        try {
            yaml.load(cacheFile.toFile());
        } catch (IOException | InvalidConfigurationException e) {
            logger.log(Level.WARNING, "Could not read perk cache " + cacheFile, e);
            return;
        }
        for (var entry : yaml.getValues(false).entrySet()) {
            try {
                var player = UUID.fromString(entry.getKey());
                if (!(entry.getValue() instanceof List<?> perks)
                        || perks.stream().anyMatch(perk -> !(perk instanceof String))) {
                    logger.warning("Ignoring invalid perk cache entry for " + player);
                    continue;
                }
                perksByPlayer.put(player, perks.stream().map(String.class::cast).toList());
            } catch (IllegalArgumentException e) {
                logger.warning("Ignoring invalid player ID in perk cache: " + entry.getKey());
            }
        }
    }

    @Override
    public Collection<Class<? extends PerkCore>> getLastUsedPerks(UUID id) {
        List<String> names;
        synchronized (this) {
            names = perksByPlayer.getOrDefault(id, List.of());
        }

        // Other plugins may register their perk classes after the cache is loaded.
        var perks = new ArrayList<Class<? extends PerkCore>>();
        for (var name : names) {
            try {
                perks.add(Class.forName(name, false, PersistentPerkCache.class.getClassLoader()).asSubclass(PerkCore.class));
            } catch (ClassNotFoundException | ClassCastException | LinkageError ignored) {
                // Leave unavailable class names in the saved data until the selection changes.
            }
        }
        return List.copyOf(perks);
    }

    @Override
    public synchronized void setLastUsedPerks(UUID id, Collection<Class<? extends PerkCore>> perks) {
        if (closingWrite != null) {
            throw new IllegalStateException("The perk cache is closed.");
        }
        Objects.requireNonNull(id);
        var names = perks.stream().map(Class::getName).toList();
        if (!names.equals(perksByPlayer.put(id, names))) {
            revision++;
        }
        if (scheduledWrite == null && revision != savedRevision) {
            scheduledWrite = writer.schedule(this::writeInBackground, writeDelayMillis, TimeUnit.MILLISECONDS);
        }
    }

    private void writeInBackground() {
        synchronized (this) {
            scheduledWrite = null;
            if (closingWrite != null) {
                return;
            }
        }
        try {
            savePending();
        } catch (IOException | RuntimeException e) {
            logger.log(Level.WARNING, "Could not save the perk cache. The changes are still pending.", e);
        }
    }

    @Override
    public void flush() {
        Future<?> save;
        synchronized (this) {
            save = closingWrite != null ? closingWrite : submitSave();
        }
        awaitSave(save);
    }

    @Override
    public void close() {
        Future<?> save;
        synchronized (this) {
            if (closingWrite == null) {
                if (scheduledWrite != null) {
                    scheduledWrite.cancel(false);
                    scheduledWrite = null;
                }
                closingWrite = submitSave();
            }
            save = closingWrite;
        }
        try {
            awaitSave(save);
        } finally {
            writer.shutdown();
        }
    }

    private Future<?> submitSave() {
        return writer.submit(() -> {
            savePending();
            return null;
        });
    }

    private void savePending() throws IOException {
        Map<UUID, List<String>> snapshot;
        long snapshotRevision;
        synchronized (this) {
            if (revision == savedRevision) {
                return;
            }
            snapshot = new LinkedHashMap<>(perksByPlayer);
            snapshotRevision = revision;
        }

        var yaml = new YamlConfiguration();
        snapshot.forEach((id, perks) -> yaml.set(id.toString(), perks));
        var parent = cacheFile.getParent();
        Files.createDirectories(parent);
        var temporaryFile = Files.createTempFile(parent, "perk-cache-", ".tmp");
        try {
            yaml.save(temporaryFile.toFile());
            replaceFile(temporaryFile);
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }

        synchronized (this) {
            savedRevision = snapshotRevision;
        }
    }

    void replaceFile(Path temporaryFile) throws IOException {
        Files.move(temporaryFile, cacheFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void awaitSave(Future<?> save) {
        boolean interrupted = false;
        try {
            while (true) {
                try {
                    save.get();
                    return;
                } catch (InterruptedException e) {
                    interrupted = true;
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof IOException io) {
                        throw new UncheckedIOException("Could not save the perk cache.", io);
                    }
                    throw new IllegalStateException("Could not save the perk cache.", e.getCause());
                }
            }
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
