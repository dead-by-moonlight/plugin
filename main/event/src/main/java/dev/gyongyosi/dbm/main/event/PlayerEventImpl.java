package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

public class PlayerEventImpl extends EventImpl implements PlayerEvent {

    private final DbmPlayer dbmPlayer;

    public PlayerEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer.getTrial());
        this.dbmPlayer = dbmPlayer;
    }

    @Override
    public final DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }
}
