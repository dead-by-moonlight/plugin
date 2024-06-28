package dev.gyongyosi.dbm.api.event.player.killer;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;

public interface KillerAboutToHitEvent extends PlayerEvent, Cancellable {
    Survivor getSurvivor();
}
