package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetGateOpenProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.killer.RememberMe;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class RememberMeImpl implements RememberMe {
    @Inject
    private Perk<RememberMe> perk;

    private int maxTokens = 4;
    private int secondsPerToken = 6;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        maxTokens = ((Number) perk.getConfig().get("maxTokens")).intValue();
        secondsPerToken = ((Number) perk.getConfig().get("secondsPerToken")).intValue();
    }

    @EventHandler
    public void onHealthChange(HealthStateChangedEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer().getTrial().getObsession())) {
            var currAmount = perk.getPerkItem().getAmount();
            if (currAmount < maxTokens)
                perk.getPerkItem().setAmount(currAmount + 1);
        }
    }

    @EventHandler
    public void onExitOpen(GetGateOpenProgressEvent e) {
        if (!e.getDbmPlayer().equals(perk.getDbmPlayer().getTrial().getObsession())) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 - (perk.getPerkItem().getAmount() * ((secondsPerToken * 4d) / e.getExitGate().getMaxProgress())));
        }
    }
}
