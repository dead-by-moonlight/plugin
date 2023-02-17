package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.List;
import java.util.Optional;


public interface Arena {
    Optional<BlockCoordinate> getLobbyCoordinate();
    BlockCoordinate getKillerSpawnpoint();
    List<BlockCoordinate> getSurvivorSpawnpoints();
    Optional<WorldObject> getWorldObject(BlockCoordinate coordinate);
    String getName();
    String getWorldName();
    Object getArenaSetting(String path);
    int getMinimumSurvivorAmount();
    int getMaximumSurvivorAmount();
    default int getMaxPlayerAmount() {
        return getSurvivorSpawnpoints().size() + 1;
    }
}
