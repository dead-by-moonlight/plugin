package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetGateOpenProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.killer.RememberMe;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class RememberMeImpl implements RememberMe {
    @Inject
    private Perk<RememberMe> perk;

    @Inject
    private int maxTokens = 4;

    @Inject
    private int secondsPerToken = 6;

    @EventHandler
    @EventFilter(target = TargetEnum.OBSESSION)
    public void onHealthChange(HealthStateChangedEvent e) {
        var currAmount = perk.getPerkItem().getAmount();
        if (currAmount < maxTokens)
            perk.getPerkItem().setAmount(currAmount + 1);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.NOT_OBSESSION)
    public void onExitOpen(GetGateOpenProgressEvent e) {
        e.addOperation(MathOperationEnum.MULTIPLY, 1 - (perk.getPerkItem().getAmount() * ((secondsPerToken * 4d) / e.getExitGate().getMaxProgress())));
    }
}
