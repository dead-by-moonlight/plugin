package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.DesperateMeasures;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class DesperateMeasuresImpl implements DesperateMeasures {

    @Inject
    private Perk<DesperateMeasures> perk;

    private double percentage = 0.14;
    private double maxPercentage = 0.56;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        maxPercentage = ((Number) perk.getConfig().get("maxPercentage")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void getHealSpeed(GetHealProgressEvent event){
        if (event.getDbmPlayer().equals(perk.getDbmPlayer())){
            event.addOperation(MathOperationEnum.MULTIPLY, 1 + Math.min(maxPercentage, percentage * getCount()));
        }
    }

    @EventHandler
    public void onHealth(HealthStateChangedEvent e) {
        if (getCount() == 0)
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        else
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    private int getCount() {
        return perk.getDbmPlayer().getTrial().getSurvivorsWithState(HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND, HealthStateEnum.ON_HOOK, HealthStateEnum.ON_KILLER, HealthStateEnum.DYING).size();
    }
}
