package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.SurvivorDiedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.SurvivorDieReasonEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class SurvivorDiedEventImpl extends PlayerEventImpl implements SurvivorDiedEvent {

    private final SurvivorDieReasonEnum reason;

    public SurvivorDiedEventImpl(Survivor survivor, SurvivorDieReasonEnum reason) {
        super(survivor);
        this.reason = reason;
    }

    @Override
    public SurvivorDieReasonEnum getReason() {
        return reason;
    }
}
