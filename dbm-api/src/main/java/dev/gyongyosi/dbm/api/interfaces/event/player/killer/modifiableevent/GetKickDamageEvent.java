package dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;

public interface GetKickDamageEvent extends PlayerEvent, Modifiable, Cancellable {
    Generator getGenerator();
}
