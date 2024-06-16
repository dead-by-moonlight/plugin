package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.api.interfaces.game.ExitGate;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.main.game.PlayArena;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SpigotPlayArena extends PlayArena {
    private final SpigotGame game;

    public SpigotPlayArena(DbmPlugin dbmPlugin, Map<String, Object> map, int survivorCount, SpigotGame game) throws InvalidArenaException {
        super(dbmPlugin.getLogger(), map, survivorCount, placeExitLevers(dbmPlugin, map));
        this.game = game;
    }

    @Override
    public void placeBlocks() {
        getWorldObjectList().forEach(w -> ConvertUtil.placeBlock(w.getBlockCoordinate(), Material.getMaterial(w.getConfig().getMaterial())));
    }

    @Override
    public void removeBlocks() {
        getWorldObjectList().forEach(w -> ConvertUtil.placeBlock(w.getBlockCoordinate(), Material.AIR));
        getExitGateList().stream().map(ExitGate::getLever).forEach(b -> ConvertUtil.placeBlock(b, Material.AIR));
    }

    private static List<ExitGateImpl> placeExitLevers(DbmPlugin dbmPlugin, Map<String, Object> map) {
        List<ExitGateImpl> exitGateImplList = new ArrayList<>();
        for (BlockCoordinate coordinate : (List<BlockCoordinate>) map.get("spawnpoints.lever")) {
            ConvertUtil.placeBlock(coordinate, Material.LEVER);
            var bounds = dbmPlugin.getBlocksInExitGateFromLever(ConvertUtil.toLocation(coordinate).getBlock()).orElseThrow();
            ExitGateImpl gate = new SpigotExitGate(coordinate, ConvertUtil.toBlockCoordinate(bounds[0].getBlock()), ConvertUtil.toBlockCoordinate(bounds[1].getBlock()));
            exitGateImplList.add(gate);
        }
        return exitGateImplList;
    }

    @Override
    public String getMaterial(BlockCoordinate blockCoordinate) {
        return ConvertUtil.toLocation(blockCoordinate).getBlock().getType().toString();
    }

    @Override
    public void setMaterial(BlockCoordinate blockCoordinate, String material) {
        var m = Material.getMaterial(material);
        if (m == null)
            throw new IllegalArgumentException("Material '" + material + "' does not exist.");
        game.addRecoverBlock(ConvertUtil.getBlock(blockCoordinate));
        ConvertUtil.placeBlock(blockCoordinate, m);
    }
}
