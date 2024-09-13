package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Empathy;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.*;

@SuppressWarnings("unused")
public class EmpathyImpl implements Empathy {
    private static final Set<HealthStateEnum> HEALTH_STATES = EnumSet.of(HealthStateEnum.INJURED, HealthStateEnum.DYING);

    private final Map<Survivor, UUID> auraIdMap = new HashMap<>();

    @Inject
    private Perk<Empathy> perk;

    private double range = 128;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getDbmPlayer() instanceof Survivor s) {
            if (e.getDbmPlayer().equals(perk.getDbmPlayer())) {
                checkSurvivors(e.getTrial().getSurvivors().stream()
                        .filter(s1 -> s1.getHealth().getState().isInGame() && !s1.equals(perk.getDbmPlayer()))
                        .toList()
                );
            } else {
                checkSurvivors(List.of(s));
            }
        }
    }

    private void checkSurvivors(List<Survivor> survivorList) {
        survivorList.forEach(this::checkSurvivor);
    }

    private void checkSurvivor(Survivor survivor) {
        if (survivor.getLocation().distance(perk.getDbmPlayer().getLocation()) <= range && HEALTH_STATES.contains(survivor.getHealth().getState())) {
            if (!auraIdMap.containsKey(survivor))
                survivor.getAura().setVisibility(createReason()).ifPresent(id -> auraIdMap.put(survivor, id));
        } else {
            if (auraIdMap.containsKey(survivor)) {
                survivor.getAura().removeVisibility(auraIdMap.remove(survivor));
            }
        }
    }

    private AuraReason createReason() {
        return new AuraReasonBuilder().setDbmPlayer(perk.getDbmPlayer()).setPerk(perk).setVisibility(true).build();
    }
}
