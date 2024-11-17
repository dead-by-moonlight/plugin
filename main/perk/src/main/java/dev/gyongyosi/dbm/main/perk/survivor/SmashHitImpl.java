package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.StunnedKillerEvent;
import dev.gyongyosi.dbm.api.event.statuseffect.StatusEffectEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.SmashHit;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.perk.util.ExhaustedUtil;

@SuppressWarnings("unused")
public class SmashHitImpl implements SmashHit {

    @Inject
    private Perk<SmashHit> perk;

    @Inject
    private double boost = 0.5;

    @Inject
    private long seconds = 4;

    @Inject
    private long exhausted = 20;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onSprint(StunnedKillerEvent e) {
        if (e.getStunReason().getBlockCoordinate().isPresent()) {
            ExhaustedUtil.usedExhaustionPerk(perk.getDbmPlayer(), boost, seconds, exhausted);
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onExhaustion(StatusEffectEvent e) {
        perk.getPerkItem().setStatus(e.isTurnedOn() ? PerkStatusEnum.DISABLED : PerkStatusEnum.READY);
    }
}
