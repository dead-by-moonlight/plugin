package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.reason.Reason;
import dev.gyongyosi.dbm.main.event.PlayerEvent;

public class StunnedKillerEvent extends PlayerEvent {

    private final int duration;
    private final Reason stunReason;
    public StunnedKillerEvent(Survivor survivor, int duration, Reason stunReason) {
        super(survivor);
        this.duration =duration;
        this.stunReason = stunReason;
    }

    public int getDuration() {
        return duration;
    }

    public Reason getStunReason() {
        return stunReason;
    }
}
