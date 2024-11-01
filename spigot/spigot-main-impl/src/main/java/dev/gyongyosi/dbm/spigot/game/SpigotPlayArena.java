package dev.gyongyosi.dbm.spigot.game;

import dev.gyongyosi.dbm.api.game.ExitGate;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.main.game.PlayArena;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SpigotPlayArena extends PlayArena {
    private final SpigotTrial trial;

    public SpigotPlayArena(DbmPlugin dbmPlugin, Map<String, Object> map, int survivorCount, SpigotTrial trial) throws InvalidArenaException {
        super(dbmPlugin.getLogger(), map, survivorCount, placeExitLevers(dbmPlugin, map));
        this.trial = trial;
    }

    @Override
    public void placeBlocks() {
        getWorldObjectList().forEach(w -> SpigotConverter.getInstance().placeBlock(w.getBlockCoordinate(), Material.getMaterial(w.getConfig().getMaterial())));
    }

    @Override
    public void removeBlocks() {
        getWorldObjectList().forEach(w -> SpigotConverter.getInstance().placeBlock(w.getBlockCoordinate(), Material.AIR));
        getExitGateList().stream().map(ExitGate::getLever).forEach(b -> SpigotConverter.getInstance().placeBlock(b, Material.AIR));
    }

    private static List<ExitGateImpl> placeExitLevers(DbmPlugin dbmPlugin, Map<String, Object> map) {
        List<ExitGateImpl> exitGateImplList = new ArrayList<>();
        if (map.get("spawnpoints.lever") != null) {
            for (BlockCoordinate coordinate : (List<BlockCoordinate>) map.get("spawnpoints.lever")) {
                SpigotConverter.getInstance().placeBlock(coordinate, Material.LEVER);
                var bounds = dbmPlugin.getBlocksInExitGateFromLever(SpigotConverter.getInstance().toLocation(coordinate).getBlock()).orElseThrow();
                ExitGateImpl gate = new SpigotExitGate(coordinate, SpigotConverter.getInstance().toBlockCoordinate(bounds[0].getBlock()), SpigotConverter.getInstance().toBlockCoordinate(bounds[1].getBlock()));
                exitGateImplList.add(gate);
            }
        }
        return exitGateImplList;
    }

    @Override
    public String getMaterial(BlockCoordinate blockCoordinate) {
        return SpigotConverter.getInstance().toLocation(blockCoordinate).getBlock().getType().toString();
    }

    @Override
    public void setMaterial(BlockCoordinate blockCoordinate, String material) {
        var m = Material.getMaterial(material);
        if (m == null)
            throw new IllegalArgumentException("Material '" + material + "' does not exist.");
        trial.addRecoverBlock(SpigotConverter.getInstance().getBlock(blockCoordinate));
        SpigotConverter.getInstance().placeBlock(blockCoordinate, m);
    }
}
