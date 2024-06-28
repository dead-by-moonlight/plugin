package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;

public interface FallSlowEvent extends PlayerEvent, Cancellable {
    int getDuration();

    void setDuration(int duration);

    int getAmplifier();

    void setAmplifier(int amplifier);
}
