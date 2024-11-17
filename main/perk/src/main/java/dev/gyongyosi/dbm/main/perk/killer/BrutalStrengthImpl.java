package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetAxeEfficiencyEvent;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetKickProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.BrutalStrength;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class BrutalStrengthImpl implements BrutalStrength {

    @Inject
    private Perk<BrutalStrength> perk;

    @EventHandler
    public void onAxe(GetAxeEfficiencyEvent e) {
        e.addOperation(MathOperationEnum.ADD, 1);
    }

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onKick(GetKickProgressEvent e) {
        e.addOperation(MathOperationEnum.MULTIPLY, 0.75);
    }
}
