package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerBrokePalletEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class KillerBrokePalletEventImpl extends PlayerEventImpl implements KillerBrokePalletEvent {
    private final BlockCoordinate palletCoordinate;

    public KillerBrokePalletEventImpl(DbmPlayer dbmPlayer, BlockCoordinate palletCoordinate) {
        super(dbmPlayer);
        this.palletCoordinate = palletCoordinate;
    }

    @Override
    public BlockCoordinate getPalletCoordinate() {
        return palletCoordinate;
    }
}
