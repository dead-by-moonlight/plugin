package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealFinishedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRecoverMaxPercentageEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Unbreakable;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class UnbreakableImpl implements Unbreakable {
    @Inject
    private Perk<Unbreakable> perk;

    @Inject
    private Survivor survivor;

    @Inject
    private double percentage = 0.35;

    private int used = 0;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onHeal(GetHealProgressEvent e) {
        if (survivor.getHealth().getState() == HealthStateEnum.DYING && e.getHealed().equals(survivor))
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onRecover(GetRecoverMaxPercentageEvent e) {
        if (used == 0)
            e.addOperation(MathOperationEnum.MULTIPLY, 1.053);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onHealFinished(HealFinishedEvent e) {
        if (e.getBeforeState() == HealthStateEnum.DYING && e.getHealers().contains(survivor)) {
            used++;
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }

}
