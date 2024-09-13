package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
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

    private double boost = 0.5;
    private long seconds = 4;
    private long exhausted = 20;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        boost = ((Number) perk.getConfig().get("boost")).doubleValue();
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        exhausted = ((Number) perk.getConfig().get("exhausted")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    public void onSprint(StunnedKillerEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && e.getStunReason().getBlockCoordinate().isPresent()) {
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
