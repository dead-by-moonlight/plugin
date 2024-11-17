package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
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

    @Inject
    private double boost = 0.5;

    @Inject
    private float staggerPercentage = 0.75f;

    @Inject
    private long seconds = 3;

    @Inject
    private long exhausted = 40;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onFall(FallSlowEvent e) {
        var optE = perk.getDbmPlayer().getStatusEffectOfType(Exhausted.class);
        if (optE.isPresent() && !optE.get().isActive()) {
            e.setDuration(Math.round(e.getDuration() * staggerPercentage));
        }
        ExhaustedUtil.usedExhaustionPerk(perk.getDbmPlayer(), boost, seconds, exhausted);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onExhaustion(StatusEffectEvent e) {
        perk.getPerkItem().setStatus(e.isTurnedOn() ? PerkStatusEnum.DISABLED : PerkStatusEnum.READY);
    }
}
