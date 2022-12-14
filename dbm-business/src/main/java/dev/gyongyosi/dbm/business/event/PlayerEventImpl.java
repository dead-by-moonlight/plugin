package dev.gyongyosi.dbm.business.event;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;

import java.util.Objects;

public class PlayerEventImpl extends EventImpl implements PlayerEvent {

    private final DbmPlayer dbmPlayer;

    public PlayerEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer.getGame());
        this.dbmPlayer = Objects.requireNonNull(dbmPlayer);
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }
}
