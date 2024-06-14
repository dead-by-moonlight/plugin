package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetStunDurationEvent;
import dev.gyongyosi.dbm.api.interfaces.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.perk.killer.Enduring;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectDbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectPerk;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.MathOperationEnum;
import dev.gyongyosi.dbm.api.util.PerkStatus;

public class EnduringImpl implements Enduring {

    @InjectDbmPlayer(isKiller = true)
    private Killer killer;

    @InjectPerk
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
