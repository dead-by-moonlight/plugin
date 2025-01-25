package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetKillerTerrorRadiusEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Oblivious;
import dev.gyongyosi.dbm.api.reflect.Inject;

public class ObliviousImpl implements Oblivious {
    @Inject
    private StatusEffect<Oblivious> statusEffect;

    @Inject
    private Survivor survivor;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void getTerrorRadius(GetKillerTerrorRadiusEvent e) {
        if (statusEffect.isActive())
            e.setCancelled(true);
    }
}
