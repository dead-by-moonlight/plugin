package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SurvivorEscapedEvent;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

public class SurvivorEscapedEventImpl extends PlayerEventImpl implements SurvivorEscapedEvent {
    private final EscapeReasonEnum escapeMethod;

    public SurvivorEscapedEventImpl(SurvivorImpl survivorImpl, EscapeReasonEnum escapeMethod) {
        super(survivorImpl);
        this.escapeMethod = escapeMethod;
    }

    @Override
    public EscapeReasonEnum getEscapeMethod() {
        return escapeMethod;
    }
}
