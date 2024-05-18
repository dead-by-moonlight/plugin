package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;

import java.util.Objects;

public class CancellablePlayerEventImpl extends CancellableEventImpl implements PlayerEvent {
    private final DbmPlayer dbmPlayer;

    public CancellablePlayerEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer.getGame());
        this.dbmPlayer = Objects.requireNonNull(dbmPlayer);
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }
}
