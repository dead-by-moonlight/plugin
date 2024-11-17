package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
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

    @Inject
    private double boost = 0.5;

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
    public void onVault(VaultEvent e) {
        if (e.isFast()) {
            ExhaustedUtil.usedExhaustionPerk(perk.getDbmPlayer(), boost, seconds, exhausted);
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onExhaustion(StatusEffectEvent e) {
        perk.getPerkItem().setStatus(e.isTurnedOn() ? PerkStatusEnum.DISABLED : PerkStatusEnum.READY);
    }
}
