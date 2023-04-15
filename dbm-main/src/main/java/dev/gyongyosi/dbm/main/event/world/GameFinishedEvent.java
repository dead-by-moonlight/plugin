package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.Event;

public final class GameFinishedEvent extends Event {

    private final boolean isForceful;

    public GameFinishedEvent(Game game, boolean isForceful) {
        super(game);
        this.isForceful = isForceful;
    }

    public boolean isForceful() {
        return isForceful;
    }
}
