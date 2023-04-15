package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEvent;

public class PalletDropEvent extends PlayerEvent {
    public PalletDropEvent(Survivor survivor) {
        super(survivor);
    }
}
