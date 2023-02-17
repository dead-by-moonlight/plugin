package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.PlayArena;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Material;

import java.util.Map;

public class SpigotPlayArena extends PlayArena {

    public SpigotPlayArena(DbmPlugin dbmPlugin, Map<String, Object> map, int survivorCount) throws InvalidArenaException {
        super(dbmPlugin.getLogger(), map, survivorCount);
    }

    @Override
    public void placeBlocks() {
        getWorldObjectWrapperList().forEach(w -> ConvertUtil.placeBlock(w.getBlockCoordinate(), Material.getMaterial(w.getMaterial())));
    }

    @Override
    public void removeBlocks() {
        getWorldObjectWrapperList().forEach(w -> ConvertUtil.placeBlock(w.getBlockCoordinate(), Material.AIR));
    }
}
