package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exhausted;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class ExhaustedImpl implements Exhausted {

    @Inject(InjectableTypeEnum.DBM_PLAYER)
    private Survivor survivor;

    @Inject(InjectableTypeEnum.STATUS_EFFECT)
    private StatusEffect<Exhausted> effect;

    @Override
    public boolean canDecreaseTime() {
        return !survivor.isSprinting();
    }

    @EventHandler
    public void onHook(HealthStateChangedEvent event){
        if (effect.isActive() && event.getDbmPlayer().equals(survivor) && event.getTo() == HealthStateEnum.ON_HOOK){
            effect.off();
        }
    }
}
