package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.event.player.both.VaultEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class VaultEventImpl extends PlayerEventImpl implements VaultEvent {
    private final boolean isFast;
    private final BlockCoordinate blockCoordinate;

    public VaultEventImpl(DbmPlayer dbmPlayer, boolean isFast, BlockCoordinate blockCoordinate) {
        super(dbmPlayer);
        this.isFast = isFast;
        this.blockCoordinate = blockCoordinate;
    }

    @Override
    public boolean isFast() {
        return isFast;
    }

    @Override
    public BlockCoordinate getBlockCoodinate() {
        return blockCoordinate;
    }
}
