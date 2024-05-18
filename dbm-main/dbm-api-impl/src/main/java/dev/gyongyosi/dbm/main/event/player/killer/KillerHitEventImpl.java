package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.KilletHitEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class KillerHitEventImpl extends PlayerEventImpl implements KilletHitEvent {
    private final Survivor hitSurvivor;

    public KillerHitEventImpl(Killer killer, Survivor hitSurvivor) {
        super(killer);
        this.hitSurvivor = hitSurvivor;
    }

    @Override
    public Survivor getHitSurvivor() {
        return hitSurvivor;
    }
}
