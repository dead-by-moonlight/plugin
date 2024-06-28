package dev.gyongyosi.dbm.api.event.player.killer;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;

/**
 * Executes after the Killer successfully hit a Survivor.
 * Cancelling this event does nothing.
 */
public interface KilletHitEvent extends PlayerEvent {
    Survivor getHitSurvivor();
}
