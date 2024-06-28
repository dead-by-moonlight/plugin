package dev.gyongyosi.dbm.api.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;

public interface GetSuccessfulAttackCooldownEvent extends PlayerEvent, Modifiable, Cancellable {
    Survivor getDamagedSurvivor();
}
