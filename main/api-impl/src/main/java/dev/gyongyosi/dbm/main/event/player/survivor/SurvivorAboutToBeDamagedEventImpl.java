package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SurvivorAboutToBeDamagedEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class SurvivorAboutToBeDamagedEventImpl extends CancellablePlayerEventImpl implements SurvivorAboutToBeDamagedEvent {
    public SurvivorAboutToBeDamagedEventImpl(Survivor survivor) {
        super(survivor);
    }
}
