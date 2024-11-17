package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.SkillCheckInitEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetSkillCheckChanceEvent;
import dev.gyongyosi.dbm.api.game.perk.killer.UnnervingPresence;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.UnnervingPresenceEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class UnnervingPresenceEffectImpl implements UnnervingPresenceEffect {
    @Inject
    private StatusEffect<UnnervingPresenceEffect> effect;

    private double oddPercentage = 0.1;
    private double zonePercentage = 0.6;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        var perkConfig = ApiHolder.getApi().getConfigOfCore(UnnervingPresence.class).orElseThrow();
        oddPercentage = ((Number) perkConfig.get("oddPercentage")).doubleValue();
        zonePercentage = ((Number) perkConfig.get("zonePercentage")).doubleValue();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onSkillCheck(GetSkillCheckChanceEvent e) {
        if (effect.isActive()) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + oddPercentage);
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void skillCheck(SkillCheckInitEvent e) {
        if (effect.isActive()) {
            e.getSkillCheck().setGoodSize((int)Math.round(e.getSkillCheck().getGoodSize() * zonePercentage));
        }
    }
}
