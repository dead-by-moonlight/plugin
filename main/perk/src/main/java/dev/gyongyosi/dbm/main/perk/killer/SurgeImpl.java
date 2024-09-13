package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.Surge;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class SurgeImpl implements Surge {

    @Inject
    private Perk<Surge> perk;

    private double range = 32;
    private double percentage = 0.08;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onDying(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.DYING) {
            e.getTrial().getArena().getWorldObjectsOfType(Generator.class).stream()
                    .filter(g -> e.getDbmPlayer().getLocation().distance(g.getBlockCoordinate()).doubleValue() < range)
                    .forEach(g -> g.getCore().regressStart(g.getCore().getMaxProgress() * percentage, 1));
        }
    }
}
