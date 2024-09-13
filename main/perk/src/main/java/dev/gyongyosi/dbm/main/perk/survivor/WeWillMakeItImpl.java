package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealFinishedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.WeWillMakeIt;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class WeWillMakeItImpl implements WeWillMakeIt {
    @Inject
    private Perk<WeWillMakeIt> perk;

    private double percentage = 1;
    private Toggleable toggleable = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        var seconds = ((Number)perk.getConfig().get("seconds")).longValue();
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onHealthChange(HealFinishedEvent e) {
        if (e.getBeforeState() == HealthStateEnum.ON_HOOK && e.getHealers().contains((Survivor) perk.getDbmPlayer())) {
            toggleable.on();
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void onHeal(GetHealProgressEvent e) {
        if (toggleable != null && toggleable.isOn() && e.getDbmPlayer().equals(perk.getDbmPlayer()) && !e.getHealed().equals(perk.getDbmPlayer())) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
        }
    }

    private void onOff() {
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }
}
