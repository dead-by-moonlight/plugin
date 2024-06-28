package dev.gyongyosi.dbm.api.game;

import dev.gyongyosi.dbm.api.game.worldobject.Interactable;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;

import java.util.List;
import java.util.Optional;


public interface Arena {
    Optional<BlockCoordinate> getLobbyCoordinate();

    BlockCoordinate getKillerSpawnpoint();

    List<BlockCoordinate> getSurvivorSpawnpointList();

    List<ExitGate> getExitGateList();

    List<Hook> getHookList();

    List<Hook> getAvailableHooks(Position p);

    <T extends WorldObjectCore> Optional<WorldObject<T>> getWorldObject(BlockCoordinate coordinate, Class<T> type);

    Optional<Interactable> getInteractable(BlockCoordinate coordinate);

    List<WorldObject<WorldObjectCore>> getWorldObjectList();

    <T extends WorldObjectCore> List<WorldObject<T>> getWorldObjectsOfType(Class<T> type);

    String getName();

    String getWorldName();

    int getMinimumSurvivorAmount();

    int getMaximumSurvivorAmount();

    String getMaterial(BlockCoordinate blockCoordinate);

    void setMaterial(BlockCoordinate blockCoordinate, String material);

    default int getMaxPlayerAmount() {
        return getSurvivorSpawnpointList().size() + 1;
    }
}
