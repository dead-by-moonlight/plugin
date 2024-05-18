package dev.gyongyosi.dbm.api.interfaces.event;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;

public interface PlayerEvent extends Event {
    DbmPlayer getDbmPlayer();
}
