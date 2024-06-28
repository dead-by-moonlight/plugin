package dev.gyongyosi.dbm.api.event;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

public interface PlayerEvent extends Event {
    DbmPlayer getDbmPlayer();
}
