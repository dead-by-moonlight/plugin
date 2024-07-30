package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerHangEvent;
import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class KillerHangEventImpl extends PlayerEventImpl implements KillerHangEvent {
    private final Survivor survivor;
    private final Hook hook;

    public KillerHangEventImpl(Killer killer, Survivor survivor, Hook hook) {
        super(killer);
        this.survivor = survivor;
        this.hook = hook;
    }

    @Override
    public Survivor getSurvivor() {
        return survivor;
    }

    @Override
    public Hook getHook() {
        return hook;
    }
}
