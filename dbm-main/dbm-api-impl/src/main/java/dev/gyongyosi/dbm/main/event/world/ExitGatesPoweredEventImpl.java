package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.ExitGatesPoweredEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

/**
 * Called when the Survivors repaired the required amount of Generators.
 */
public final class ExitGatesPoweredEventImpl extends EventImpl implements ExitGatesPoweredEvent {

    public ExitGatesPoweredEventImpl(Game game) {
        super(game);
    }
}
