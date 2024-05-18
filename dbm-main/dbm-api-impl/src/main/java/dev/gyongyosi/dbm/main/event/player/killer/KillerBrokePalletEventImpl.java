package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.KillerBrokePalletEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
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
