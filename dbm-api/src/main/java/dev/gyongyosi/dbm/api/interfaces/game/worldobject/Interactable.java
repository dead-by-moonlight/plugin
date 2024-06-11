package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.InteractionType;

import java.util.Set;

public interface Interactable {
    Set<DbmPlayer> getInteractingPlayers();

    void startInteraction(DbmPlayer dbmPlayer, InteractionType type);

    void stopInteraction(DbmPlayer dbmPlayer);
}
