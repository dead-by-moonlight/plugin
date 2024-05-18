package dev.gyongyosi.dbm.api.interfaces.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public interface KillerBrokePalletEvent extends PlayerEvent {
    BlockCoordinate getPalletCoordinate();
}
