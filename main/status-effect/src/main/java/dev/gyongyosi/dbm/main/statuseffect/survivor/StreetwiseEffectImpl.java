package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.survivor.Streetwise;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.StreetwiseEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class StreetwiseEffectImpl implements StreetwiseEffect {

    private double percentage = 0;

    @Inject
    private Survivor survivor;

    @Inject
    private StatusEffect<StreetwiseEffect> statusEffect;

    @EventHandler
    public void onStart(GameStartedEvent e) {
        var perkConfig = DeadByMoonlightApi.getApiInstance().getConfigOfCore(Streetwise.class).orElseThrow();
        percentage = ((Number) perkConfig.get("percentage")).doubleValue();
    }

    @EventHandler
    public void onItemUse(GetItemUsageEvent event) {
        if (statusEffect.isActive() && survivor.equals(event.getDbmPlayer()))
            event.addOperation(MathOperationEnum.DIVIDE, 1 + percentage);
    }
}
