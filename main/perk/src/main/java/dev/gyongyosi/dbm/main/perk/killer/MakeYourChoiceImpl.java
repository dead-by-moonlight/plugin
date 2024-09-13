package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealFinishedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.MakeYourChoice;
import dev.gyongyosi.dbm.api.game.perk.killer.RememberMe;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AlertReason;
import dev.gyongyosi.dbm.api.game.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exposed;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class MakeYourChoiceImpl implements MakeYourChoice {

    @Inject
    private Perk<RememberMe> perk;

    private Toggleable toggleable = null;

    private long exposedTime;
    private double range;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        exposedTime = ((Number) perk.getConfig().get("exposedTime")).longValue();
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        long cooldown = ((Number) perk.getConfig().get("cooldown")).longValue();
        toggleable = e.getTrial().createToggleable(cooldown * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::cooldownOff);
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    private void cooldownOff() {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onUnhook(HealFinishedEvent event){
        if (!toggleable.isOn() && event.getBeforeState() == HealthStateEnum.ON_HOOK && !event.getHealers().contains((Survivor) event.getDbmPlayer())){
            Survivor unhookedBy = event.getHealers().stream().findFirst().orElseThrow();
            if (unhookedBy.getLocation().distance(perk.getDbmPlayer().getLocation()) > range){
                var optExposed = unhookedBy.getStatusEffectOfType(Exposed.class);
                optExposed.ifPresent(exposedStatusEffect -> exposedStatusEffect.on(exposedTime * 20));
                // TODO: Survivor scream
                AlertReason reason = new AlertReasonBuilder().setDbmPlayer(unhookedBy).setPerk(perk).build();
                ((Killer) perk.getDbmPlayer()).alert(reason, unhookedBy.getLocation());
                toggleable.on();
                perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
            }
        }
    }
}
