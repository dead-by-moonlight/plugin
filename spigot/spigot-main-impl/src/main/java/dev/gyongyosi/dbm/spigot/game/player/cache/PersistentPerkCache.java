package dev.gyongyosi.dbm.spigot.game.player.cache;

import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PersistentPerkCache extends MemoryPerkCache {

    private final Logger logger;
    private final File perkCacheFile;
    private final YamlConfiguration perkCache;
    private boolean loaded = false;

    public PersistentPerkCache(Logger logger, File perkCacheFile) {
        this.logger = logger;
        this.perkCacheFile = perkCacheFile;
        if (!perkCacheFile.exists()) {
            try {
                perkCacheFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        this.perkCache = YamlConfiguration.loadConfiguration(perkCacheFile);
        for (var entry : perkCache.getValues(false).entrySet()) {
            var id = UUID.fromString(entry.getKey());
            var perks = new ArrayList<Class<? extends PerkCore>>();
            ((List<String>)entry.getValue()).stream()
                    .map(name -> {
                        try {
                            return Class.forName(name);
                        } catch (ClassNotFoundException ex) {
                            return null;
                        }
                    })
                    .map(c -> {
                            try {
                                return (Class<? extends PerkCore>)c;
                            } catch (Exception e) {
                                return null;
                            }
                    })
                    .filter(Objects::nonNull)
                    .forEach(perks::add);
            setLastUsedPerks(id, perks);
        }
        loaded = true;
    }

    @Override
    public void setLastUsedPerks(UUID id, Collection<Class<? extends PerkCore>> perks) {
        super.setLastUsedPerks(id, perks);
        perkCache.set(id.toString(), perks.stream().map(Class::getName).toList());
        if (loaded) {
            Thread.startVirtualThread(this::flush);
        }
    }

    @Override
    public void flush() {
        try {
            synchronized (perkCacheFile) {
                perkCache.save(perkCacheFile);
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Couldn't save Perk Cache to file.", e);
        }
    }
}
