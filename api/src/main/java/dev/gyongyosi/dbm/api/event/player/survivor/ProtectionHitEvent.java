package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;

import java.util.Set;

public interface ProtectionHitEvent extends PlayerEvent, Cancellable {
    Set<Survivor> getProctectedSurvivorSet();
}
