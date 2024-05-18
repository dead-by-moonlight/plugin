package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.GameFinishedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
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
