package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.FallSlowEvent;
import dev.gyongyosi.dbm.api.event.statuseffect.StatusEffectEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.BalancedLanding;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exhausted;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.perk.util.ExhaustedUtil;

@SuppressWarnings("unused")
public class BalancedLandingImpl implements BalancedLanding {

    @Inject
    private Perk<BalancedLanding> perk;

    private double boost = 0.5;
    private float staggerPercentage = 0.75f;
    private long seconds = 3;
    private long exhausted = 40;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        boost = ((Number) perk.getConfig().get("boost")).doubleValue();
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        exhausted = ((Number) perk.getConfig().get("exhausted")).longValue();
        staggerPercentage = ((Number) perk.getConfig().get("staggerPercentage")).floatValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    public void onFall(FallSlowEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer())) {
            var optE = e.getDbmPlayer().getStatusEffectOfType(Exhausted.class);
            if (optE.isPresent() && !optE.get().isActive()) {
                e.setDuration(Math.round(e.getDuration() * staggerPercentage));
            }
            ExhaustedUtil.usedExhaustionPerk(perk.getDbmPlayer(), boost, seconds, exhausted);
        }
    }

    @EventHandler
    public void onExhaustion(StatusEffectEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer())) {
            perk.getPerkItem().setStatus(e.isTurnedOn() ? PerkStatusEnum.DISABLED : PerkStatusEnum.READY);
        }
    }
}
