package dev.gyongyosi.dbm.business.event.world;

import dev.gyongyosi.dbm.api.interfaces.Game;
import dev.gyongyosi.dbm.business.event.EventImpl;

/**
 * Called when the Survivors repaired the required amount of Generators.
 */
public final class ExitGatesPoweredEvent extends EventImpl {

    public ExitGatesPoweredEvent(Game game) {
        super(game);
    }
}
