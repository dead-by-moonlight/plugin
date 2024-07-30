package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SurvivorEscapedEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class SurvivorEscapedEventImpl extends PlayerEventImpl implements SurvivorEscapedEvent {
    private final EscapeReasonEnum escapeMethod;

    public SurvivorEscapedEventImpl(Survivor survivor, EscapeReasonEnum escapeMethod) {
        super(survivor);
        this.escapeMethod = escapeMethod;
    }

    @Override
    public EscapeReasonEnum getEscapeMethod() {
        return escapeMethod;
    }
}
