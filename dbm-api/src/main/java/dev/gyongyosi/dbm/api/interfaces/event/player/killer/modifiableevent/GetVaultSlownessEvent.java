package dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public interface GetVaultSlownessEvent extends PlayerEvent, Modifiable, Cancellable {
    BlockCoordinate getBlockCoordinate();
}
