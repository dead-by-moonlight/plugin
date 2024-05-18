package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;

import java.util.Set;

public interface ProtectionHitEvent extends PlayerEvent, Cancellable {
    Set<Survivor> getProctectedSurvivorSet();
}
