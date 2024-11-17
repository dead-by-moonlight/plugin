package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.survivor.ProveThyself;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.ProveThyselfEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.StreetwiseEffect;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashSet;
import java.util.Set;

@SuppressWarnings("unused")
public class ProveThyselfEffectImpl implements ProveThyselfEffect {

    @Inject
    private Survivor survivor;

    @Inject
    private StatusEffect<StreetwiseEffect> statusEffect;

    private double percentage = 0.1;
    private double maxPercentage = 0.3;
    private double range = 4;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        var perkConfig = ApiHolder.getApi().getConfigOfCore(ProveThyself.class).orElseThrow();
        percentage = ((Number) perkConfig.get("percentage")).doubleValue();
        maxPercentage = ((Number) perkConfig.get("maxPercentage")).doubleValue();
        range = ((Number) perkConfig.get("range")).doubleValue();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onRepair(GetRepairProgressEvent event) {
        if (statusEffect.isActive())
            event.addOperation(MathOperationEnum.MULTIPLY, 1 + getPercentage());
    }

    private double getPercentage() {
        Set<Survivor> repairingSurvivors = new HashSet<>();
        survivor.getTrial().getArena().getWorldObjectsOfType(Generator.class).stream()
                .map(WorldObject::getInteractingPlayers).filter(Survivor.class::isInstance)
                .map(Survivor.class::cast)
                .filter(s -> s.getLocation().distance(survivor.getLocation()) <= range && !s.equals(survivor))
                .forEach(repairingSurvivors::add);

        return Math.min(repairingSurvivors.size() * percentage, maxPercentage);
    }
}
