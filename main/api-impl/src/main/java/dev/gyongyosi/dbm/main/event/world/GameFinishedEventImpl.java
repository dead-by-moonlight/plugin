package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.GameFinishedEvent;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

public final class GameFinishedEventImpl extends EventImpl implements GameFinishedEvent {

    private final boolean isForceful;

    public GameFinishedEventImpl(Game game, boolean isForceful) {
        super(game);
        this.isForceful = isForceful;
    }

    @Override
    public boolean isForceful() {
        return isForceful;
    }
}
