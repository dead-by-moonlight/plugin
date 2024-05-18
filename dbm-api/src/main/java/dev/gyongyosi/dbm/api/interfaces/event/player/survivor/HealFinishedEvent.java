package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;

import java.util.Set;

public interface HealFinishedEvent extends PlayerEvent {
    Set<Survivor> getHealers();

    HealthStateEnum getBeforeState();

    HealthStateEnum getCurrentState();
}
