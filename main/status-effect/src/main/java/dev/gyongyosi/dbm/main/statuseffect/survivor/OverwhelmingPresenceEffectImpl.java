package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.game.perk.killer.OverwhelmingPresence;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.OverwhelmingPresenceEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class OverwhelmingPresenceEffectImpl implements OverwhelmingPresenceEffect {

    @Inject
    private StatusEffect<OverwhelmingPresenceEffect> effect;

    private double percentage = 1;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        var perkConfig = ApiHolder.getApi().getConfigOfCore(OverwhelmingPresence.class).orElseThrow();
        percentage = ((Number) perkConfig.get("percentage")).doubleValue();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onItemUsage(GetItemUsageEvent e) {
        if (effect.isActive()) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
        }
    }
}
