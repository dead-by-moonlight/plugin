package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.KillerHangEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

public class KillerHangEventImpl extends PlayerEventImpl implements KillerHangEvent {
    private final SurvivorImpl survivorImpl;
    private final Hook hook;

    public KillerHangEventImpl(KillerImpl killerImpl, SurvivorImpl survivorImpl, Hook hook) {
        super(killerImpl);
        this.survivorImpl = survivorImpl;
        this.hook = hook;
    }

    @Override
    public SurvivorImpl getSurvivor() {
        return survivorImpl;
    }

    @Override
    public Hook getHook() {
        return hook;
    }
}
