package dev.gyongyosi.dbm.api.game.worldobject;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.InteractionType;

import java.util.Set;

public interface Interactable {
    Set<DbmPlayer> getInteractingPlayers();

    void startInteraction(DbmPlayer dbmPlayer, InteractionType type);

    void stopInteraction(DbmPlayer dbmPlayer);
}
