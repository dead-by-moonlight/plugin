package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.main.event.EventImpl;

public final class TrialStartedEventImpl extends EventImpl implements TrialStartedEvent {

    private final TrialStartTypeEnum startType;

    public TrialStartedEventImpl(Trial trial, TrialStartTypeEnum startType) {
        super(trial);
        this.startType = startType;
    }

    @Override
    public TrialStartTypeEnum getStartType() {
        return startType;
    }
}
