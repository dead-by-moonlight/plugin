package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;

public interface DamageToStateEvent extends PlayerEvent {
    HealthStateEnum getFrom();
    HealthStateEnum getTo();
    void setTo(final HealthStateEnum to);
}
