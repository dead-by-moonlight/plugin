package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exhausted;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class ExhaustedImpl implements Exhausted {

    @Inject
    private Survivor survivor;

    @Inject
    private StatusEffect<Exhausted> effect;

    @Override
    public boolean canDecreaseTime() {
        return !survivor.isSprinting();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onHook(HealthStateChangedEvent event){
        if (effect.isActive() && event.getTo() == HealthStateEnum.ON_HOOK){
            effect.off();
        }
    }
}
