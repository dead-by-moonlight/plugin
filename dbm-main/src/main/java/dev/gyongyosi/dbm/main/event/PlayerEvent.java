package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;

import java.util.Objects;

public class PlayerEvent extends Event implements dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent {

    private final DbmPlayer dbmPlayer;

    public PlayerEvent(DbmPlayer dbmPlayer) {
        super(dbmPlayer.getGame());
        this.dbmPlayer = Objects.requireNonNull(dbmPlayer);
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }
}
