package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;

import java.util.Set;

public interface HealFinishedEvent extends PlayerEvent {
    Set<Survivor> getHealers();

    HealthStateEnum getBeforeState();

    HealthStateEnum getCurrentState();
}
