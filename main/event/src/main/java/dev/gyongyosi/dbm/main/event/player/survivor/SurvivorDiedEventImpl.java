package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SurvivorDiedEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.DeathReasonEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class SurvivorDiedEventImpl extends PlayerEventImpl implements SurvivorDiedEvent {

    private final DeathReasonEnum reason;

    public SurvivorDiedEventImpl(Survivor survivor, DeathReasonEnum reason) {
        super(survivor);
        this.reason = reason;
    }

    @Override
    public DeathReasonEnum getReason() {
        return reason;
    }
}
