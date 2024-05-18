package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.KillerAboutToHitEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class KillerAboutToHitEventImpl extends CancellablePlayerEventImpl implements KillerAboutToHitEvent {
    private final Survivor survivor;

    public KillerAboutToHitEventImpl(Killer killer, Survivor survivor) {
        super(killer);
        this.survivor = survivor;
    }

    @Override
    public Survivor getSurvivor() {
        return survivor;
    }
}
