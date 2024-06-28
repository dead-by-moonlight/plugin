package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.PalletDropEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class PalletDropEventImpl extends PlayerEventImpl implements PalletDropEvent {
    public PalletDropEventImpl(Survivor survivor) {
        super(survivor);
    }
}
