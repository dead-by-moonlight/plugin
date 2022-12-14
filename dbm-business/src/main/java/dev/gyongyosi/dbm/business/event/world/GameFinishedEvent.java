package dev.gyongyosi.dbm.business.event.world;

import dev.gyongyosi.dbm.api.interfaces.Game;
import dev.gyongyosi.dbm.business.event.EventImpl;

public final class GameFinishedEvent extends EventImpl {

    private final boolean isForceful;

    public GameFinishedEvent(Game game, boolean isForceful) {
        super(game);
        this.isForceful = isForceful;
    }

    public boolean isForceful() {
        return isForceful;
    }
}
