package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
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
    public void onStart(TrialStartedEvent e) {
        var perkConfig = ApiHolder.getApi().getConfigOfCore(Streetwise.class).orElseThrow();
        percentage = ((Number) perkConfig.get("percentage")).doubleValue();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onItemUse(GetItemUsageEvent event) {
        if (statusEffect.isActive())
            event.addOperation(MathOperationEnum.DIVIDE, 1 + percentage);
    }
}
