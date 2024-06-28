package dev.gyongyosi.dbm.api.event.player.both;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;

public interface VaultEvent extends PlayerEvent {
    boolean isFast();

    BlockCoordinate getBlockCoodinate();
}
