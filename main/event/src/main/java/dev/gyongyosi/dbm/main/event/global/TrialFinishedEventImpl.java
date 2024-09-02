package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.TrialFinishedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.main.event.EventImpl;

public final class TrialFinishedEventImpl extends EventImpl implements TrialFinishedEvent {

    private final boolean isForceful;

    public TrialFinishedEventImpl(Trial trial, boolean isForceful) {
        super(trial);
        this.isForceful = isForceful;
    }

    @Override
    public boolean isForceful() {
        return isForceful;
    }
}
