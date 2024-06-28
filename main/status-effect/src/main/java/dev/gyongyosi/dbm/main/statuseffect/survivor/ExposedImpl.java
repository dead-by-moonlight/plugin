package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.survivor.DamageToStateEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Broken;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exposed;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class ExposedImpl implements Exposed {

    @Inject(InjectableTypeEnum.DBM_PLAYER)
    private Survivor survivor;

    @Inject(InjectableTypeEnum.STATUS_EFFECT)
    private StatusEffect<Broken> statusEffect;

    @EventHandler
    public void setToState(DamageToStateEvent event){
        if (statusEffect.isActive() && event.getDbmPlayer().equals(survivor) && survivor.getHealth().getState() == HealthStateEnum.HEALTHY){
            var optEnd = survivor.getStatusEffectOfType(Endurance.class);
            if (optEnd.isEmpty() || !optEnd.get().isActive())
                event.setTo(HealthStateEnum.DYING);
        }
    }
}
