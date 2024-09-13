package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.ExitGatesPoweredEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Adrenaline;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.perk.util.ExhaustedUtil;

@SuppressWarnings("unused")
public class AdrenalineImpl implements Adrenaline {

    @Inject
    private Perk<Adrenaline> perk;

    private double boost = 0.5;
    private long seconds = 3;
    private long exhausted = 40;

    private Toggleable toggleable = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        boost = ((Number) perk.getConfig().get("boost")).doubleValue();
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        exhausted = ((Number) perk.getConfig().get("exhausted")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
    }

    @EventHandler
    public void onExitGates(ExitGatesPoweredEvent e) {
        ExhaustedUtil.usedExhaustionPerk(perk.getDbmPlayer(), boost, seconds, exhausted, false);
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        toggleable.on();
        if (perk.getDbmPlayer() instanceof Survivor s) {
            switch (s.getHealth().getState()) {
                case INJURED -> s.getHealth().setHealthy();
                case DEEP_WOUND, DYING -> s.getHealth().setInjured(false);
                default -> {
                    // Does not heal
                }
            }
        }
    }

    private void onOff() {
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }
}
