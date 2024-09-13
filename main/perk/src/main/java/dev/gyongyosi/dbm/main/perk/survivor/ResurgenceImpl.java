package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Resurgence;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class ResurgenceImpl implements Resurgence {

    @Inject
    private Perk<Resurgence> perk;

    private double percentage = 0.7;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onHealthChange(HealthStateChangedEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && e.getFrom() == HealthStateEnum.ON_HOOK && perk.getDbmPlayer() instanceof Survivor s) {
            s.getHealth().setHealProgress(s.getHealth().getMaxHealProgress() * percentage);
        }
    }
}
