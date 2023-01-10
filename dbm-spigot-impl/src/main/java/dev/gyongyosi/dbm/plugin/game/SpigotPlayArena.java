package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.main.game.PlayArena;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import org.bukkit.configuration.MemorySection;

public class SpigotPlayArena extends PlayArena {

    public SpigotPlayArena(DbmPlugin dbmPlugin, MemorySection memorySection) {
        super(memorySection.getValues(true));
    }

    // TODO
    @Override
    public void spawnEverything() {

    }

    @Override
    public void removeEverything() {

    }
}
