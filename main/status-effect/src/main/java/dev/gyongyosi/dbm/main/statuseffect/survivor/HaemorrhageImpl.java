package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetScratchMarkDurationEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Haemorrhage;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class HaemorrhageImpl implements Haemorrhage {
    @Inject(InjectableTypeEnum.STATUS_EFFECT)
    private StatusEffect<Haemorrhage> effect;

    @Inject(InjectableTypeEnum.DBM_PLAYER)
    private Survivor survivor;

    private Toggleable timer;

    @EventHandler
    public void onStart(GameStartedEvent e) {
        timer = e.getGame().createToggleableTimer(0, 20);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, this::tick);
    }

    @Override
    public void turnedOn(long delay) {
        timer.on();
    }

    @Override
    public void turnedOff() {
        timer.off();
    }

    private void tick() {
        if (effect.isActive() && survivor.getHealth().getState() == HealthStateEnum.INJURED) {
            var amount = 0.07 * survivor.getHealth().getMaxHealProgress();
            survivor.getHealth().setHealProgress(survivor.getHealth().getHealProgress() - amount);
        }
    }

    @EventHandler
    public void scratchMark(GetScratchMarkDurationEvent event){
        if (effect.isActive() && event.getDbmPlayer().equals(effect.getDbmPlayer())){
            event.addOperation(MathOperationEnum.ADD, 50);
        }
    }
}
