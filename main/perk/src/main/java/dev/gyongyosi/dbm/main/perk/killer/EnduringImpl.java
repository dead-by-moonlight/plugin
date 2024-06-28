package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetStunDurationEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatus;
import dev.gyongyosi.dbm.api.game.perk.killer.Enduring;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class EnduringImpl implements Enduring {

    @Inject(InjectableTypeEnum.DBM_PLAYER)
    private Killer killer;

    @Inject(InjectableTypeEnum.PERK)
    private Perk<Enduring> perk;

    @EventHandler
    public void onStart(GameStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatus.ENABLED);
    }

    @EventHandler
    public void onStunEvent(GetStunDurationEvent e) {
        if (killer.getCarrying().isEmpty())
            e.addOperation(MathOperationEnum.DIVIDE, 2);
    }

    @EventHandler
    public void onStatusChange(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.ON_KILLER)
            perk.getPerkItem().setStatus(PerkStatus.DISABLED);
        else if (e.getFrom() == HealthStateEnum.ON_KILLER)
            perk.getPerkItem().setStatus(PerkStatus.ENABLED);
    }
}
