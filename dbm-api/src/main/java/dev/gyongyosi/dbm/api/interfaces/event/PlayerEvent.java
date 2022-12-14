package dev.gyongyosi.dbm.api.interfaces.event;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;

public interface PlayerEvent extends Event{
    DbmPlayer getDbmPlayer();
}
