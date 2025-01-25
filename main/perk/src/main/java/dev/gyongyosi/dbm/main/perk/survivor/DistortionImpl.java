package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.aura.AddReasonEvent;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetScratchMarkDurationEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Distortion;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class DistortionImpl implements Distortion {

    @Inject
    private Perk<Distortion> perk;

    @Inject
    private Survivor survivor;

    private int maxTokens = 3;

    @Inject
    private long seconds = 10;

    @Inject
    private int tokens = 3;

    @Inject
    private long rechargeSeconds = 30;

    private long rechargeTicks = 30 * 20;

    private long ticks = 0;

    private Toggleable tokenToggleable = null;
    private Killer killer = null;

    @EventHandler
    public void onStart(WorldInitEvent e) {
        maxTokens = tokens;
        rechargeTicks = rechargeSeconds * 20;
        tokenToggleable = e.getTrial().createToggleable(seconds * 20);
        Toggleable rechargeTimer = e.getTrial().createToggleableTimer(0, 1);
        rechargeTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        perk.getPerkItem().setAmount(tokens);
        var optK = e.getTrial().getKiller();
        optK.ifPresent(value -> killer = value);
    }

    private void onTick() {
        if (killer != null && tokens < maxTokens && killer.isInTerrorRadius(survivor)) {
            ticks++;
            if (ticks == rechargeTicks) {
                setTokens(tokens + 1);
                ticks = 0;
            }
        }
    }

    private void setTokens(int token) {
        tokens = token;
        if (tokens > 1)
            perk.getPerkItem().setAmount(tokens);
        if (tokens == 0)
            perk.getPerkItem().setStatus(PerkStatusEnum.READY);
        else
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onAura(AddReasonEvent e) {
        if (!(perk.getDbmPlayer() instanceof Survivor s) || s.getHealth().getState() != HealthStateEnum.DYING) {
            if (!tokenToggleable.isOn() && tokens > 0) {
                e.setCancelled(true);
                setTokens(tokens - 1);
                tokenToggleable.on();
                if (perk.getDbmPlayer() instanceof Survivor s)
                    s.calculateScratchMarkDuration();
            }
            else if (tokenToggleable.isOn()) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void getScratchMark(GetScratchMarkDurationEvent e) {
        if (tokenToggleable.isOn()) {
            e.setCancelled(true);
        }
    }
}
