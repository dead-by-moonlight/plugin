package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.reason.Reason;

public interface StunnedKillerEvent extends PlayerEvent {
    int getDuration();

    Reason getStunReason();
}
