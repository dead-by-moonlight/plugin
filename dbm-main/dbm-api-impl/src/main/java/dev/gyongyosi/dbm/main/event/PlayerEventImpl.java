package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;

public class PlayerEventImpl extends EventImpl implements PlayerEvent {

    private final DbmPlayer dbmPlayer;

    public PlayerEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer.getGame());
        this.dbmPlayer = dbmPlayer;
    }

    @Override
    public final DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }
}
