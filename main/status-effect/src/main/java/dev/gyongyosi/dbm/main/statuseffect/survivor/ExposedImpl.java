package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.DamageToStateEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exposed;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class ExposedImpl implements Exposed {

    @Inject
    private Survivor survivor;

    @Inject
    private StatusEffect<Exposed> statusEffect;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void setToState(DamageToStateEvent event){
        if (statusEffect.isActive() && survivor.getHealth().getState() == HealthStateEnum.HEALTHY){
            var optEnd = survivor.getStatusEffectOfType(Endurance.class);
            if (optEnd.isEmpty() || !optEnd.get().isActive())
                event.setTo(HealthStateEnum.DYING);
        }
    }
}
