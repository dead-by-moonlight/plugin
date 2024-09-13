package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.killer.KillerHitEvent;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetSuccessfulAttackCooldownEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.SaveTheBestForLast;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class SaveTheBestForLastImpl implements SaveTheBestForLast {

    @Inject
    private Perk<SaveTheBestForLast> perk;

    private double percentage = 4;
    private int maxTokens = 8;
    private int lostTokens = 2;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        maxTokens = ((Number) perk.getConfig().get("maxTokens")).intValue();
        lostTokens = ((Number) perk.getConfig().get("lostTokens")).intValue();
    }

    @EventHandler
    public void onHit(KillerHitEvent event) {
        Survivor obsession = event.getDbmPlayer().getTrial().getObsession();
        if (event.getHitSurvivor().equals(obsession)) {
            int amount = perk.getPerkItem().getAmount();
            amount = Math.max(0, amount - lostTokens);
            if (amount == 0) {
                perk.getPerkItem().setAmount(1);
                perk.getPerkItem().setStatus(PerkStatusEnum.READY);
            } else {
                perk.getPerkItem().setAmount(amount);
                perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
            }
        } else if (obsession.getHealth().getState() != HealthStateEnum.DEAD && perk.getPerkItem().getAmount() < maxTokens) {
            perk.getPerkItem().setAmount(perk.getPerkItem().getAmount() + 1);
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void getAttackCooldown(GetSuccessfulAttackCooldownEvent event) {
        if (perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED)
            event.addOperation(MathOperationEnum.MULTIPLY, 1 - perk.getPerkItem().getAmount() * (percentage / 100d));
    }
}
