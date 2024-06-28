package dev.gyongyosi.dbm.api.event.player.killer;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;

public interface KillerBrokePalletEvent extends PlayerEvent {
    BlockCoordinate getPalletCoordinate();
}
