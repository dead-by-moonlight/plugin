package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class PlayerMoveEventImpl extends PlayerEventImpl implements PlayerMoveEvent {

    private final Position from;
    private final Position to;

    public PlayerMoveEventImpl(DbmPlayer dbmPlayer, Position from, Position position) {
        super(dbmPlayer);
        this.from = from;
        to = position;
    }

    @Override
    public Position getFrom() {
        return from;
    }

    @Override
    public Position getTo() {
        return to;
    }
}
