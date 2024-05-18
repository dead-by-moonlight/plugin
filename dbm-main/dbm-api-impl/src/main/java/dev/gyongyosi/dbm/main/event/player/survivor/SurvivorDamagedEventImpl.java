package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.SurvivorDamagedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class SurvivorDamagedEventImpl extends CancellablePlayerEventImpl implements SurvivorDamagedEvent {
    public SurvivorDamagedEventImpl(Survivor survivor) {
        super(survivor);
    }
}
