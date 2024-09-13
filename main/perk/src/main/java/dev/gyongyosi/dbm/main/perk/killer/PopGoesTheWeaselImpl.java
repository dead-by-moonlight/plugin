package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.GeneratorKickedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.PopGoesTheWeasel;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class PopGoesTheWeaselImpl implements PopGoesTheWeasel {

    @Inject
    private Perk<PopGoesTheWeasel> perk;

    private double percentage = 0.2;
    private Toggleable toggleable = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        long seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.ON, () -> perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED));
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, () -> perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED));
    }

    @EventHandler
    public void onHook(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.ON_HOOK)
            toggleable.on();
    }

    @EventHandler
    public void onDamage(GeneratorKickedEvent e) {
        if (perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED) {
            e.getGenerator().setProgress(e.getGenerator().getProgress() - (e.getGenerator().getProgress() * percentage));
            toggleable.off();
        }
    }
}
