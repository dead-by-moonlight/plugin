package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.ProveThyself;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.ProveThyselfEffect;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class ProveThyselfImpl implements ProveThyself {

    @Inject
    private Perk<ProveThyself> perk;

    private double range = 4;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        perk.getDbmPlayer().getStatusEffectOfType(ProveThyselfEffect.class).ifPresent(StatusEffect::on);
        var toggleable = e.getTrial().createToggleableTimer(0, 5);
        toggleable.addRunnable(ToggleableEventTypeEnum.TICK, this::giveProveThyself);
    }

    private void giveProveThyself() {
        for (Survivor s : perk.getDbmPlayer().getTrial().getSurvivors()) {
            if (s.getHealth().getState().isInGame()) {
                if (s.getLocation().distance(perk.getDbmPlayer().getLocation()) <= range) {
                    s.getStatusEffectOfType(ProveThyselfEffect.class).ifPresent(StatusEffect::on);
                } else {
                    s.getStatusEffectOfType(ProveThyselfEffect.class).ifPresent(StatusEffect::off);
                }
            }
        }
    }
}
