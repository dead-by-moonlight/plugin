package dev.gyongyosi.dbm.main.statuseffect.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.aura.AddReasonEvent;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetKillerTerrorRadiusEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.killer.Undetectable;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class UndetectableImpl implements Undetectable {

    @Inject
    private StatusEffect<Undetectable> statusEffect;

    @Inject
    private Killer killer;

    @EventHandler
    public void getTerrorRadius(GetKillerTerrorRadiusEvent e) {
        if (statusEffect.isActive())
            e.setCancelled(true);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void addAuraReason(AddReasonEvent e) {
        if (statusEffect.isActive() && !e.getWatcher().equals(killer))
            e.setCancelled(true);
    }
}
