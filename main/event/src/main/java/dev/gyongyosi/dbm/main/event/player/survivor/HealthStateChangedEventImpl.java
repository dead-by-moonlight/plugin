package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class HealthStateChangedEventImpl extends PlayerEventImpl implements HealthStateChangedEvent {
    private final HealthStateEnum from;
    private final HealthStateEnum to;

    public HealthStateChangedEventImpl(Survivor survivor, HealthStateEnum from, HealthStateEnum to) {
        super(survivor);
        this.from = from;
        this.to = to;
    }

    @Override
    public HealthStateEnum getFrom() {
        return from;
    }

    @Override
    public HealthStateEnum getTo() {
        return to;
    }
}
