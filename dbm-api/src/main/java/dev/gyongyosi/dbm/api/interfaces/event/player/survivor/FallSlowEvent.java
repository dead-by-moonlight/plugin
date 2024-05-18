package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;

public interface FallSlowEvent extends PlayerEvent, Cancellable {
    int getDuration();

    void setDuration(int duration);

    int getAmplifier();

    void setAmplifier(int amplifier);
}
