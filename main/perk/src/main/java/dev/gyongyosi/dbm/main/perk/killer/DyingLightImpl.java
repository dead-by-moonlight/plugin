package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.ObsessionChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.DyingLight;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class DyingLightImpl implements DyingLight {

    @Inject
    private Perk<DyingLight> perk;

    private double percentage = 0.03;
    private long maxTokens = 11;

    private long tokens = 0;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        maxTokens = ((Number) perk.getConfig().get("maxTokens")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onChange(HealthStateChangedEvent e) {
        var obs = e.getTrial().getObsession();
        if (e.getTo() == HealthStateEnum.ON_HOOK && !e.getDbmPlayer().equals(obs) && obs.getHealth().getState() != HealthStateEnum.DEAD) {
            tokens = Math.min(tokens+1, maxTokens);
            changePerkItem();
        } else if (e.getTo() == HealthStateEnum.DEAD && e.getDbmPlayer().equals(obs)) {
            changePerkItem();
        }
    }

    @EventHandler
    public void onObsessionChange(ObsessionChangedEvent e) {
        changePerkItem();
    }

    @EventHandler
    public void onRepair(GetRepairProgressEvent e) {
        if (!e.getDbmPlayer().equals(e.getTrial().getObsession()) && perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED) {
            e.addOperation(MathOperationEnum.DIVIDE, 1 + (tokens * percentage));
        }
    }

    @EventHandler
    public void onHeal(GetHealProgressEvent e) {
        if (!e.getDbmPlayer().equals(e.getTrial().getObsession()) && perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED) {
            e.addOperation(MathOperationEnum.DIVIDE, 1 + (tokens * percentage));
        } else if (e.getDbmPlayer().equals(e.getTrial().getObsession())) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + (maxTokens * percentage));
        }
    }

    private void changePerkItem() {
        if (tokens == 0 || perk.getDbmPlayer().getTrial().getObsession().getHealth().getState() == HealthStateEnum.DEAD) {
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
            perk.getPerkItem().setAmount(1);
        } else {
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
            perk.getPerkItem().setAmount((int)tokens);
        }
    }
}
