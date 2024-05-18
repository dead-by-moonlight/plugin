package dev.gyongyosi.dbm.api.interfaces.event.player.both;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public interface VaultEvent extends PlayerEvent {
    boolean isFast();

    BlockCoordinate getBlockCoodinate();
}
