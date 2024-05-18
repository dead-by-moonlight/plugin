package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.StunnedKillerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.reason.Reason;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class StunnedKillerEventImpl extends PlayerEventImpl implements StunnedKillerEvent {

    private final int duration;
    private final Reason stunReason;

    public StunnedKillerEventImpl(Survivor survivor, int duration, Reason stunReason) {
        super(survivor);
        this.duration = duration;
        this.stunReason = stunReason;
    }

    @Override
    public int getDuration() {
        return duration;
    }

    @Override
    public Reason getStunReason() {
        return stunReason;
    }
}
