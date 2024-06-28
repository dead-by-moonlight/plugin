package dev.gyongyosi.dbm.api.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;

public interface GetKickDamageEvent extends PlayerEvent, Modifiable, Cancellable {
    Generator getGenerator();
}
