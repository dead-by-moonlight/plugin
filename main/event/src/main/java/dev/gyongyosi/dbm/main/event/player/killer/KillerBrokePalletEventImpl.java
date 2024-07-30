package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerBrokePalletEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

import java.util.ArrayList;
import java.util.List;

public class KillerBrokePalletEventImpl extends PlayerEventImpl implements KillerBrokePalletEvent {
    private final List<BlockCoordinate> palletCoordinates;

    public KillerBrokePalletEventImpl(DbmPlayer dbmPlayer, List<BlockCoordinate> palletCoordinates) {
        super(dbmPlayer);
        this.palletCoordinates = palletCoordinates;
    }

    @Override
    public List<BlockCoordinate> getPalletCoordinates() {
        return new ArrayList<>(palletCoordinates);
    }
}
