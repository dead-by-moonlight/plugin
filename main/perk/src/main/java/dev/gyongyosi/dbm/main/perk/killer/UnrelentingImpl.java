package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetMissedAttackCooldownEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.Unrelenting;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class UnrelentingImpl implements Unrelenting {
    @Inject
    private Killer killer;

    @Inject
    private Perk<Unrelenting> perk;

    private double percentage = 0;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
    }

    @EventHandler
    public void onStunEvent(GetMissedAttackCooldownEvent e) {
        e.addOperation(MathOperationEnum.DIVIDE, 1 + percentage);
    }
}
