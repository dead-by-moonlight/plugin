package dev.gyongyosi.dbm.api.interfaces.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;

public interface KillerAboutToHitEvent extends PlayerEvent, Cancellable {
    Survivor getSurvivor();
}
