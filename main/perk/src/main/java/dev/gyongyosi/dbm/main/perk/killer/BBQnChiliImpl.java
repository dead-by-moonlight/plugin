package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.BBQnChili;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings("unused")
public class BBQnChiliImpl implements BBQnChili {

    @Inject
    private Perk<BBQnChili> perk;

    private final Map<DbmPlayer, UUID> auraIds = new HashMap<>();

    private double range = 40;
    private Toggleable toggleable = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        long seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    private void onOff() {
        auraIds.forEach((key, value) -> key.getAura().removeVisibility(value));
        auraIds.clear();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onHook(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.ON_HOOK)
            activate(e.getDbmPlayer());
    }

    private void activate(DbmPlayer dbmPlayer) {
        var hook = dbmPlayer.getTrial().getArena().getHookList().stream()
                .filter(h -> h.getSurvivor().isPresent() && h.getSurvivor().get().equals(dbmPlayer))
                .findFirst().orElseThrow();

        dbmPlayer.getTrial().getSurvivors().stream()
                .filter(s -> s.getHealth().getState().isInGame() && s.getLocation().distance(hook.getPlayerPosition()) < range)
                .forEach(s -> {
                    var id = s.getAura().setVisibility(getReason());
                    id.ifPresent(i -> auraIds.put(s, i));
                });
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        toggleable.on();
    }

    private AuraReason getReason() {
        return new AuraReasonBuilder().setDbmPlayer(perk.getDbmPlayer()).setPerk(perk).build();
    }
}
