package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatus;
import dev.gyongyosi.dbm.api.game.perk.survivor.Streetwise;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.StreetwiseEffect;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class StreetwiseImpl implements Streetwise {

    private double range = 0;
    private double percentage = 100;
    private long linger = 20;
    private Toggleable toggleable;

    @Inject(InjectableTypeEnum.PERK)
    private Perk<StreetwiseImpl> perk;

    @EventHandler
    public void onStart(GameStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        linger = ((Number) perk.getConfig().get("linger")).longValue();
        perk.getPerkItem().setStatus(PerkStatus.ENABLED);
        toggleable = e.getGame().createToggleableTimer(0, 5);
        toggleable.addRunnable(ToggleableEventTypeEnum.TICK, this::giveStreetwise);
        toggleable.on();
    }

    private void giveStreetwise() {
        perk.getDbmPlayer().getGame().getSurvivors().stream()
                .filter(s -> s.getLocation().distance(perk.getDbmPlayer().getLocation()) <= range)
                .forEach(s -> s.getStatusEffectOfType(StreetwiseEffect.class).orElseThrow().on(linger));
    }

    @EventHandler
    public void onItemUse(GetItemUsageEvent event) {
        if (event.getDbmPlayer().getLocation().distance(perk.getDbmPlayer().getLocation()) <= range)
            event.addOperation(MathOperationEnum.DIVIDE, 1 + percentage);
    }
}
