package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.GeneratingArena;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.*;

public class GeneratingArenaImpl implements GeneratingArena {

    private BlockCoordinate killerSpawnpoint;
    private List<BlockCoordinate> survivorSpawnpoints;
    private final Map<WorldObjectConfig, Stack<WorldObjectRecord>> worldObjectConfigMap = new HashMap<>();

    @Override
    public BlockCoordinate getKillerSpawnpoint() {
        return killerSpawnpoint;
    }

    @Override
    public List<BlockCoordinate> getSurvivorSpawnpoints() {
        return survivorSpawnpoints;
    }

    @Override
    public Map<WorldObjectConfig, Stack<WorldObjectRecord>> getWorldObjectConfigs() {
        return worldObjectConfigMap;
    }

    public void setKillerSpawnpoint(BlockCoordinate blockCoordinate) {
        killerSpawnpoint = blockCoordinate;
    }

    public void setSurvivorSpawnpoints(List<BlockCoordinate> blockCoordinates) {
        survivorSpawnpoints = Collections.unmodifiableList(blockCoordinates);
    }
}
