package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;

public interface HealthStateChangedEvent extends PlayerEvent {
    HealthStateEnum getFrom();

    HealthStateEnum getTo();
}
