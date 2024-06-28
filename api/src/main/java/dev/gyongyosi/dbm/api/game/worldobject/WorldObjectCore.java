package dev.gyongyosi.dbm.api.game.worldobject;

import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.GeneratingArena;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.InteractionType;

import java.util.List;
import java.util.Map;

public interface WorldObjectCore extends ComponentCore {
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
