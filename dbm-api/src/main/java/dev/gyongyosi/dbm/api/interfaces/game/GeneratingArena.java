package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * This class represent an Arena that is being generated.
 */
public interface GeneratingArena {
    BlockCoordinate getKillerSpawnpoint();

    List<BlockCoordinate> getSurvivorSpawnpoints();

    Map<WorldObjectConfig, Stack<WorldObjectRecord>> getWorldObjectConfigs();
}
