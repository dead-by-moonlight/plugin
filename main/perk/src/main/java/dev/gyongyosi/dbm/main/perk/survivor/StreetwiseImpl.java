package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Streetwise;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.StreetwiseEffect;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class StreetwiseImpl implements Streetwise {

    private double range = 0;
    private double percentage = 0;
    private long linger = 20;

    @Inject
    private Perk<StreetwiseImpl> perk;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        linger = ((Number) perk.getConfig().get("linger")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        Toggleable toggleable = e.getTrial().createToggleableTimer(0, 5);
        toggleable.addRunnable(ToggleableEventTypeEnum.TICK, this::giveStreetwise);
        toggleable.on();
    }

    private void giveStreetwise() {
        perk.getDbmPlayer().getTrial().getSurvivors().stream()
                .filter(s -> s.getHealth().getState().isInGame())
                .filter(s -> s.getLocation().distance(perk.getDbmPlayer().getLocation()) <= range)
                .forEach(s -> s.getStatusEffectOfType(StreetwiseEffect.class).orElseThrow().on(linger));
    }

    @EventHandler
    public void onItemUse(GetItemUsageEvent event) {
        if (event.getDbmPlayer().getLocation().distance(perk.getDbmPlayer().getLocation()) <= range)
            event.addOperation(MathOperationEnum.DIVIDE, 1 + percentage);
    }
}
