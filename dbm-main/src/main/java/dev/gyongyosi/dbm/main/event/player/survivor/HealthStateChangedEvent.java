package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.main.event.PlayerEvent;

public class HealthStateChangedEvent extends PlayerEvent {
    private final HealthStateEnum from;
    private final HealthStateEnum to;

    public HealthStateChangedEvent(Survivor survivor, HealthStateEnum from, HealthStateEnum to) {
        super(survivor);
        this.from = from;
        this.to = to;
    }

    public HealthStateEnum getFrom() {
        return from;
    }

    public HealthStateEnum getTo() {
        return to;
    }
}
