package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.reason.Reason;

public interface StunnedKillerEvent extends PlayerEvent {
    int getDuration();

    Reason getStunReason();
}
