package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealSpeedEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Mangled;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class MangledImpl implements Mangled {

    @Inject(InjectableTypeEnum.STATUS_EFFECT)
    private StatusEffect<Mangled> effect;

    @EventHandler
    public void healthChanged(HealthStateChangedEvent event){
        if (effect.isActive() && event.getTo() == HealthStateEnum.HEALTHY)
            effect.off();
    }

    @EventHandler
    public void getHealSpeed(GetHealSpeedEvent event){
        if (effect.isActive() && event.getHealed().equals(effect.getDbmPlayer()))
            event.addOperation(MathOperationEnum.MULTIPLY, 0.8);
    }
}
