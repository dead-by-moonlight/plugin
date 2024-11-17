package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.CanSelfHealEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.game.item.Medkit;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.SelfCare;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class SelfCareImpl implements SelfCare {
    @Inject
    private Perk<SelfCare> perk;

    @Inject
    private double percentage = 0.35;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onHealth(HealthStateChangedEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer())) {
            if (e.getTo() == HealthStateEnum.INJURED)
                perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
            else
                perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onSelfHeal(CanSelfHealEvent e) {
        e.setCanSelfHeal(true);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onHeal(GetHealProgressEvent e) {
        if (e.isSelfHeal()) {
            if (e.getDbmPlayer() instanceof Survivor s) {
                var optItem = s.getItem();
                if (optItem.isPresent()) {
                    var item = optItem.get();
                    if (s.isItemInHands() && item.isUsable() && item.getCore() instanceof Medkit)
                        return;
                }
            }
            e.addOperation(MathOperationEnum.MULTIPLY, percentage);
        }
    }
}
