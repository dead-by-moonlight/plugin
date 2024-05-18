package dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;

public interface GetMissedAttackCooldownEvent extends PlayerEvent, Modifiable, Cancellable {

}
