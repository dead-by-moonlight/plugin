package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.Insidious;
import dev.gyongyosi.dbm.api.game.statuseffect.killer.Undetectable;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class InsidiousImpl implements Insidious {
    @Inject
    private Perk<Insidious> perk;

    @Inject
    private long seconds = 2;

    private boolean enabled = false;
    private long requiredTicks = Long.MAX_VALUE;
    private long ticks = 0;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        requiredTicks = seconds * 20;
        Toggleable timer = e.getTrial().createToggleableTimer(0, 1);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        timer.on();
    }

    private void onTick() {
        if (ticks < requiredTicks)
            ticks++;
        else {
            if (!enabled) {
                setUndetectableEffect(true);
                enabled = true;
            }
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onMove(PlayerMoveEvent e) {
        if (e.getTo().distance(e.getFrom()) > 0.0001) {
            ticks = 0;
            enabled = false;
            setUndetectableEffect(false);
        }
    }

    private void setUndetectableEffect(boolean value) {
        perk.getDbmPlayer().getStatusEffectOfType(Undetectable.class).ifPresent(u -> {
            if (value)
                u.on();
            else
                u.off();
        });
        perk.getPerkItem().setStatus(value ? PerkStatusEnum.ENABLED : PerkStatusEnum.DISABLED);
    }
}
