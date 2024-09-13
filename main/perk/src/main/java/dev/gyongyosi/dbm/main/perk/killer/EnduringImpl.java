package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetStunDurationEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.Enduring;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class EnduringImpl implements Enduring {

    @Inject
    private Killer killer;

    @Inject
    private Perk<Enduring> perk;

    private double percentage = 0;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
    }

    @EventHandler
    public void onStunEvent(GetStunDurationEvent e) {
        if (killer.getCarrying().isEmpty())
            e.addOperation(MathOperationEnum.MULTIPLY, 1 - percentage);
    }

    @EventHandler
    public void onStatusChange(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.ON_KILLER)
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        else if (e.getFrom() == HealthStateEnum.ON_KILLER)
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }
}
