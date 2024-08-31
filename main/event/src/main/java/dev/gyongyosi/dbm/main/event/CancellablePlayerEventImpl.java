package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

import java.util.Objects;

public class CancellablePlayerEventImpl extends CancellableEventImpl implements PlayerEvent {
    private final DbmPlayer dbmPlayer;

    public CancellablePlayerEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer.getTrial());
        this.dbmPlayer = Objects.requireNonNull(dbmPlayer);
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }
}
