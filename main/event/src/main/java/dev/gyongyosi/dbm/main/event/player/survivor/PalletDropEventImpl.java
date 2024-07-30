package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.PalletDropEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

import java.util.ArrayList;
import java.util.List;

public class PalletDropEventImpl extends PlayerEventImpl implements PalletDropEvent {
    private final List<BlockCoordinate> palletCoordinates;

    public PalletDropEventImpl(Survivor survivor, List<BlockCoordinate> palletCoordinates) {
        super(survivor);
        this.palletCoordinates = palletCoordinates;
    }

    @Override
    public List<BlockCoordinate> getPalletCoordinates() {
        return new ArrayList<>(palletCoordinates);
    }
}
