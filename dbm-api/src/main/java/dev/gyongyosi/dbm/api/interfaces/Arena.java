package dev.gyongyosi.dbm.api.interfaces;

import dev.gyongyosi.dbm.api.util.Coordinate;

import java.util.List;
import java.util.Optional;


public interface Arena {
    boolean isUsable();
    String errorMessage();
    void spawnEverything();
    void removeEverything();
    Optional<Coordinate> getLobbyCoordinate();
    List<Coordinate> getSurvivorSpawnCoordinates();
    List<Coordinate> getKillerSpawnCoordinates();
    List<Coordinate> getWorldObjectCoordinates();
    String getName();
    String getWorldName();
    Object getArenaSetting(String path);
}
