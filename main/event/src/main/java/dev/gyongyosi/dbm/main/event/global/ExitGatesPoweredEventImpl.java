package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.ExitGatesPoweredEvent;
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
