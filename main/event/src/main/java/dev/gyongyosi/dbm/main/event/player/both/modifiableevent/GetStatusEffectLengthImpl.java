package dev.gyongyosi.dbm.main.event.player.both.modifiableevent;

import dev.gyongyosi.dbm.api.event.statuseffect.modifiableevent.GetStatusEffectLengthEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetStatusEffectLengthImpl extends ModifiablePlayerEventImpl implements GetStatusEffectLengthEvent {
    private final StatusEffect<StatusEffectCore> statusEffect;

    @SuppressWarnings("unchecked")
    public GetStatusEffectLengthImpl(DbmPlayer dbmPlayer, double baseNumber, StatusEffect<? extends StatusEffectCore> statusEffect) {
        super(dbmPlayer, baseNumber);
        this.statusEffect = (StatusEffect<StatusEffectCore>) statusEffect;
    }

    @Override
    public StatusEffect<StatusEffectCore> getStatusEffect() {
        return statusEffect;
    }
}
