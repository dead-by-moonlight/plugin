package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.BloodEcho;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exhausted;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Haemorrhage;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class BloodEchoImpl implements BloodEcho {

    @Inject
    private Perk<BloodEcho> perk;

    private Toggleable toggleable = null;


    private long seconds = 45;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        long cooldown = ((Number) perk.getConfig().get("cooldown")).longValue();
        toggleable = e.getTrial().createToggleable(cooldown * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    private void onOff() {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onHook(HealthStateChangedEvent event){
        if (event.getTo() == HealthStateEnum.ON_HOOK && !toggleable.isOn()){
            for (Survivor s : event.getTrial().getSurvivorsWithState(HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND)){
                var optHae = s.getStatusEffectOfType(Haemorrhage.class);
                optHae.ifPresent(hae -> hae.on(seconds * 20));
                var optExh = s.getStatusEffectOfType(Exhausted.class);
                optExh.ifPresent(exh -> exh.on(seconds * 20));
            }
            toggleable.on();
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }

}
