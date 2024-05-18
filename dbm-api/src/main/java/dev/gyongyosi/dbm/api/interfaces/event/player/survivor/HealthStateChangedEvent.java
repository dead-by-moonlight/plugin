package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;

public interface HealthStateChangedEvent extends PlayerEvent {
    HealthStateEnum getFrom();

    HealthStateEnum getTo();
}
