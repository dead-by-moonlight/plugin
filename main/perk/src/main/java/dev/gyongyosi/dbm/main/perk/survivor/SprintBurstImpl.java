package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.SprintChangeEvent;
import dev.gyongyosi.dbm.api.event.statuseffect.StatusEffectEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.SprintBurst;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.perk.util.ExhaustedUtil;

@SuppressWarnings("unused")
public class SprintBurstImpl implements SprintBurst {

    @Inject
    private Perk<SprintBurst> perk;

    @Inject
    private double boost = 0.5;

    @Inject
    private long seconds = 3;

    @Inject
    private long exhausted = 40;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        boost = ((Number) perk.getConfig().get("boost")).doubleValue();
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        exhausted = ((Number) perk.getConfig().get("exhausted")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onSprint(SprintChangeEvent e) {
        if (e.isSprintingNow()) {
            ExhaustedUtil.usedExhaustionPerk(perk.getDbmPlayer(), boost, seconds, exhausted);
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onExhaustion(StatusEffectEvent e) {
        perk.getPerkItem().setStatus(e.isTurnedOn() ? PerkStatusEnum.DISABLED : PerkStatusEnum.READY);
    }
}
