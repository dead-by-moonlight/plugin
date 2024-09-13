package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.VaultEvent;
import dev.gyongyosi.dbm.api.event.statuseffect.StatusEffectEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Lithe;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.perk.util.ExhaustedUtil;

@SuppressWarnings("unused")
public class LitheImpl implements Lithe {

    @Inject
    private Perk<Lithe> perk;

    private double boost = 0.5;
    private long seconds = 3;
    private long exhausted = 40;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        boost = ((Number) perk.getConfig().get("boost")).doubleValue();
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        exhausted = ((Number) perk.getConfig().get("exhausted")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    public void onVault(VaultEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && e.isFast()) {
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
