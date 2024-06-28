package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.DamageToStateEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

import java.util.EnumSet;
import java.util.Set;

public class DamageToStateEventImpl extends PlayerEventImpl implements DamageToStateEvent {
    private static final Set<HealthStateEnum> ALLOWED_VALUES = EnumSet.of(HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND, HealthStateEnum.DYING);
    private final HealthStateEnum from;
    private HealthStateEnum to;

    public DamageToStateEventImpl(Survivor survivor, HealthStateEnum to) {
        super(survivor);
        this.from = survivor.getHealth().getState();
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

    @Override
    public void setTo(HealthStateEnum to) {
        if (!ALLOWED_VALUES.contains(to)) {
            throw new IllegalArgumentException("Invalid value for to: " + to);
        }
        this.to = to;
    }
}
