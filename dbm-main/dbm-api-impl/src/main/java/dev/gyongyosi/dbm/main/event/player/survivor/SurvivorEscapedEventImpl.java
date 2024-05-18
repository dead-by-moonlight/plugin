package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.SurvivorEscapedEvent;
import dev.gyongyosi.dbm.api.util.EscapeMethodEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

public class SurvivorEscapedEventImpl extends PlayerEventImpl implements SurvivorEscapedEvent {
    private final EscapeMethodEnum escapeMethod;

    public SurvivorEscapedEventImpl(SurvivorImpl survivorImpl, EscapeMethodEnum escapeMethod) {
        super(survivorImpl);
        this.escapeMethod = escapeMethod;
    }

    @Override
    public EscapeMethodEnum getEscapeMethod() {
        return escapeMethod;
    }
}
