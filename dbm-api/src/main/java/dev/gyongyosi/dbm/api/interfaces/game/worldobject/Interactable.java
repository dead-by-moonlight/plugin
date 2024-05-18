package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;

import java.util.Set;

public interface Interactable {
    Set<DbmPlayer> getInteractingPlayers();

    void startInteraction(DbmPlayer dbmPlayer);

    void stopInteraction(DbmPlayer dbmPlayer);
}
