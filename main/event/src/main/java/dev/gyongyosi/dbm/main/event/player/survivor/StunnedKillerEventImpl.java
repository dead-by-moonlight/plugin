package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.StunnedKillerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.Reason;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class StunnedKillerEventImpl extends PlayerEventImpl implements StunnedKillerEvent {

    private final int duration;
    private final Reason stunReason;
    private final boolean carryingSurvivorRescued;

    public StunnedKillerEventImpl(Survivor survivor, int duration, Reason stunReason, boolean carryingSurvivorRescued) {
        super(survivor);
        this.duration = duration;
        this.stunReason = stunReason;
        this.carryingSurvivorRescued = carryingSurvivorRescued;
    }

    @Override
    public int getDuration() {
        return duration;
    }

    @Override
    public Reason getStunReason() {
        return stunReason;
    }

    @Override
    public boolean isCarryingSurvivorRescued() {
        return carryingSurvivorRescued;
    }
}
