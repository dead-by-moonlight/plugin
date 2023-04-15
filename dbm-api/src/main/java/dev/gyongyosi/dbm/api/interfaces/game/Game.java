package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface Game {
    void announce(String message);
    void runEvent(Event event);
    boolean getInProgress();
    default boolean isFull() {
        return getMaxPlayerAmount() == getPlayerCount();
    }
    Set<Survivor> getSurvivors();
    Optional<Killer> getKiller();
    int getMaxPlayerAmount();
    Optional<WorldObject> getWorldObject(BlockCoordinate blockCoordinate);
    default int getPlayerCount() {
        if (getKiller().isPresent())
            return getSurvivors().size() + 1;
        else
            return getSurvivors().size();
    }

    default boolean contains(UUID uuid) {
        if (getSurvivors().stream().anyMatch(s -> s.getId().equals(uuid)))
            return true;
        return (getKiller().isPresent() && getKiller().get().getId().equals(uuid));
    }
    boolean updateObjective(String objectiveName, int value);
}
