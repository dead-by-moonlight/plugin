package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SurvivorDamagedEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class SurvivorDamagedEventImpl extends PlayerEventImpl implements SurvivorDamagedEvent {
    public SurvivorDamagedEventImpl(Survivor survivor) {
        super(survivor);
    }
}
