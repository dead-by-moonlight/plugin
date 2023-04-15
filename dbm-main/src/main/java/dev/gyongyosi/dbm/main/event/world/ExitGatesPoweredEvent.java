package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.Event;

/**
 * Called when the Survivors repaired the required amount of Generators.
 */
public final class ExitGatesPoweredEvent extends Event {

    public ExitGatesPoweredEvent(Game game) {
        super(game);
    }
}
