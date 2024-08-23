package dev.gyongyosi.dbm.main.statuseffect.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.aura.AddAuraReasonEvent;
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
    public void addAuraReason(AddAuraReasonEvent e) {
        if (statusEffect.isActive() && killer.equals(e.getPlayer()) && !e.getWatcher().equals(killer))
            e.setCancelled(true);
    }
}
