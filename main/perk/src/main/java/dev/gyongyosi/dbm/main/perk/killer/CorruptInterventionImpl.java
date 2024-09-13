package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.CorruptIntervention;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.Comparator;
import java.util.List;

@SuppressWarnings("unused")
public class CorruptInterventionImpl implements CorruptIntervention {

    @Inject
    private Perk<CorruptIntervention> perk;

    private long seconds = 120;
    private int generators = 3;
    private List<WorldObject<Generator>> generatorList = null;
    private final Comparator<WorldObject<?>> distance = (w1, w2) ->
        Double.compare(w2.getBlockCoordinate().toPosition().distance(perk.getDbmPlayer().getLocation()),
                w1.getBlockCoordinate().toPosition().distance(perk.getDbmPlayer().getLocation()));

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        generators = ((Number) perk.getConfig().get("generators")).intValue();
        block(e.getTrial());
    }

    private void block(Trial trial) {
        generatorList = trial.getArena().getWorldObjectsOfType(Generator.class).stream()
                .sorted(distance)
                .limit(generators).toList();
        generatorList.forEach(g -> g.getCore().setBlocked(true));
        var t = trial.createToggleable(seconds * 20);
        t.addRunnable(ToggleableEventTypeEnum.OFF, this::enable);
        t.on();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    private void enable() {
        generatorList.forEach(g -> g.getCore().setBlocked(false));
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }
}
