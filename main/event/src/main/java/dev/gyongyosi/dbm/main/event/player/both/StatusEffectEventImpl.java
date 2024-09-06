package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.event.statuseffect.StatusEffectEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class StatusEffectEventImpl extends PlayerEventImpl implements StatusEffectEvent {
    private final StatusEffect<StatusEffectCore> statusEffect;
    private final boolean turnedOn;

    @SuppressWarnings("unchecked")
    public StatusEffectEventImpl(DbmPlayer dbmPlayer, StatusEffect<? extends StatusEffectCore> statusEffect, boolean turnedOn) {
        super(dbmPlayer);
        this.statusEffect = (StatusEffect<StatusEffectCore>) statusEffect;
        this.turnedOn = turnedOn;
    }

    @Override
    public StatusEffect<StatusEffectCore> getStatusEffect() {
        return statusEffect;
    }

    @Override
    public boolean isTurnedOn() {
        return turnedOn;
    }
}
