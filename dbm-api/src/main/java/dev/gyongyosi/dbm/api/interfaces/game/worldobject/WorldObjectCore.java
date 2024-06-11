package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.GeneratingArena;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.InteractionType;

import java.util.List;
import java.util.Map;

public interface WorldObjectCore {
    default boolean canSpawn(GeneratingArena generatingArena, WorldObjectRecord selectedRecord) {
        return true;
    }

    default void startInteraction(DbmPlayer player, InteractionType type) {
    }

    default void stopInteraction(DbmPlayer player) {
    }

    default List<String> getArenaConfigurationErrorList(final Map<String, Object> arenaConfiguration) {
        return null;
    }
}
