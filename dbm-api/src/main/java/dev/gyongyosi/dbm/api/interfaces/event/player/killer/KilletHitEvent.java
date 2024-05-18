package dev.gyongyosi.dbm.api.interfaces.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;

/**
 * Executes after the Killer successfully hit a Survivor.
 * Cancelling this event does nothing.
 */
public interface KilletHitEvent extends PlayerEvent {
    Survivor getHitSurvivor();
}
