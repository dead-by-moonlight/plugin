package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.ExitGatesPoweredEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.main.event.EventImpl;

/**
 * Called when the Survivors repaired the required amount of Generators.
 */
public final class ExitGatesPoweredEventImpl extends EventImpl implements ExitGatesPoweredEvent {

    public ExitGatesPoweredEventImpl(Trial trial) {
        super(trial);
    }
}
