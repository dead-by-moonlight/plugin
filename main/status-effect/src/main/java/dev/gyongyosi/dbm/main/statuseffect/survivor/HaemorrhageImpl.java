package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetScratchMarkDurationEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Haemorrhage;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetHaemorrhagePercentageEventImpl;

@SuppressWarnings("unused")
public class HaemorrhageImpl implements Haemorrhage {
    @Inject
    private StatusEffect<Haemorrhage> effect;

    @Inject
    private Survivor survivor;

    private Toggleable timer;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        timer = e.getTrial().createToggleableTimer(0, 20);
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
        if (effect.isActive() && (survivor.getHealth().getState() == HealthStateEnum.INJURED || survivor.getHealth().getState() == HealthStateEnum.DEEP_WOUND)) {
            var e = new GetHaemorrhagePercentageEventImpl(survivor);
            survivor.getTrial().runEvent(e);
            double percentage = e.calculateResult();
            var amount = percentage * survivor.getHealth().getMaxHealProgress();
            var currProgress = survivor.getHealth().getHealProgress();
            if (currProgress > 0) {
                if (currProgress - amount < 0)
                    amount = currProgress;
                survivor.getHealth().setHealProgress(currProgress - amount);
            }
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void scratchMark(GetScratchMarkDurationEvent event){
        if (effect.isActive()){
            event.addOperation(MathOperationEnum.ADD, 50);
        }
    }
}
