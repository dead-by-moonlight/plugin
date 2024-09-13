package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.Thanatophobia;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.ThanatophobiaEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashSet;
import java.util.Set;

@SuppressWarnings("unused")
public class ThanatophobiaImpl implements Thanatophobia {

    private final Set<Survivor> survivorSet = new HashSet<>();

    @Inject
    private Killer killer;

    @Inject
    private Perk<Thanatophobia> perk;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onHealthChange(HealthStateChangedEvent e) {
        Survivor survivor = (Survivor) e.getDbmPlayer();
        if (e.getTo() == HealthStateEnum.INJURED || e.getTo() == HealthStateEnum.DEEP_WOUND
                || e.getTo() == HealthStateEnum.DYING || e.getTo() == HealthStateEnum.ON_KILLER
                || e.getTo() == HealthStateEnum.ON_HOOK)
            survivorSet.add(survivor);
        else
            survivorSet.remove(survivor);

        handleSurvivors();

        perk.getPerkItem().setAmount(Math.max(1, survivorSet.size()));
        if(survivorSet.isEmpty())
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        else
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    private void handleSurvivors() {
        if (!survivorSet.isEmpty()) {
            for (var s : killer.getTrial().getSurvivors()) {
                var se = s.getStatusEffectOfType(ThanatophobiaEffect.class);
                if (se.isPresent() && s.getHealth().getState().isInGame()) {
                    var thanSE = se.get();
                    thanSE.getCore().setAmount(Math.min(4, survivorSet.size()));
                    thanSE.on();
                }
            }
        } else {
            for (var s : killer.getTrial().getSurvivors()) {
                var se = s.getStatusEffectOfType(ThanatophobiaEffect.class);
                if (se.isPresent() && s.getHealth().getState().isInGame()) {
                    var thanSE = se.get();
                    thanSE.off();
                }
            }
        }
    }
}
