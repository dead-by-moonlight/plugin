package dev.gyongyosi.dbm.api.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;

public interface GetMissedAttackCooldownEvent extends PlayerEvent, Modifiable, Cancellable {

}
