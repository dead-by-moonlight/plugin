package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HookRescueEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Kindred;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.util.Pair;

import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public class KindredImpl implements Kindred {
    @Inject
    private Perk<Kindred> perk;

    private final Set<DbmPlayer> hookedSurvivors = new HashSet<>();
    private final Map<DbmPlayer, List<Pair<DbmPlayer, UUID>>> auraSeeMap = new HashMap<>();

    private double selfRange = 16;
    private double otherRange = 16;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        selfRange = ((Number)perk.getConfig().get("selfRange")).doubleValue();
        otherRange = ((Number)perk.getConfig().get("otherRange")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onHealthChange(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.ON_HOOK) {
            hookedSurvivors.add(e.getDbmPlayer());
            activate();
        }
    }

    @EventHandler
    public void onUnhook(HookRescueEvent e) {
        hookedSurvivors.remove(e.getDbmPlayer());
        if (hookedSurvivors.isEmpty())
            deactivate();
        else if (!hookedSurvivors.contains(perk.getDbmPlayer()))
            removeOtherAuras();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED && e.getDbmPlayer() instanceof Killer k) {
            var rangeSet = hookedSurvivors.stream()
                    .filter(p -> inRange(p, k))
                    .collect(Collectors.toSet());
            if (!rangeSet.isEmpty()) {
                if (rangeSet.contains(perk.getDbmPlayer())) {
                    handleKillerAura(KillerAuraStatus.ALL);
                } else {
                    handleKillerAura(KillerAuraStatus.PERK_USER);
                }
            } else {
                handleKillerAura(KillerAuraStatus.NONE);
            }
        }
    }

    private void handleKillerAura(KillerAuraStatus status) {
        switch (status) {
            case ALL -> {
                for (var s : perk.getDbmPlayer().getTrial().getSurvivors().stream()
                        .filter(s -> s.getHealth().getState().isInGame())
                        .toList()) {
                    addAura(s, s.getTrial().getKiller().orElseThrow());
                }
            }
            case PERK_USER -> {
                for (var e : auraSeeMap.entrySet()) {
                    if (!e.getKey().equals(perk.getDbmPlayer())) {
                        e.getValue().stream()
                                .filter(p -> p.first().equals(p.first().getTrial().getKiller().orElseThrow()))
                                .forEach(p -> p.first().getAura().removeVisibility(p.second()));
                    }
                }
                var perkUserList = auraSeeMap.getOrDefault(perk.getDbmPlayer(), new ArrayList<>());
                if (perkUserList.stream().noneMatch(p -> p.first().equals(perk.getDbmPlayer().getTrial().getKiller().orElseThrow()))) {
                    addAura(perk.getDbmPlayer(), perk.getDbmPlayer().getTrial().getKiller().orElseThrow());
                }
            }
            case NONE -> {
                for (var e : auraSeeMap.entrySet()) {
                    var list = e.getValue();
                    list.removeIf(p -> p.first().equals(perk.getDbmPlayer().getTrial().getKiller().orElseThrow()));
                }
            }
        }
    }

    private boolean inRange(DbmPlayer player, Killer k) {
        double range = player.equals(perk.getDbmPlayer()) ? selfRange : otherRange;
        return player.getLocation().distance(k.getLocation()) < range;
    }

    private void activate() {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        if (hookedSurvivors.contains(perk.getDbmPlayer())) {
            for (var s : perk.getDbmPlayer().getTrial().getSurvivors().stream()
                    .filter(s -> s.getHealth().getState().isInGame())
                    .toList()) {
                handlePlayer(s);
            }
        } else {
            handlePlayer(perk.getDbmPlayer());
        }
    }

    private void handlePlayer(DbmPlayer player) {
        for (var s : perk.getDbmPlayer().getTrial().getSurvivors().stream()
                .filter(s -> s.getHealth().getState().isInGame() && !s.equals(player))
                .toList()) {
            addAura(player, s);
        }
    }

    private void addAura(DbmPlayer player, DbmPlayer player2) {
        var list = auraSeeMap.getOrDefault(player, new ArrayList<>());
        if (list.stream().noneMatch(p -> p.first().equals(player2))) {
            player2.getAura().setVisibility(createReason(player)).ifPresent(id -> list.add(new Pair<>(player2, id)));
            auraSeeMap.put(player, list);
        }
    }

    private AuraReason createReason(DbmPlayer player) {
        return new AuraReasonBuilder().setPerk(perk).setDbmPlayer(player).setVisibility(true).build();
    }

    private void deactivate() {
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        removeOtherAuras();
        var list = auraSeeMap.getOrDefault(perk.getDbmPlayer(), new ArrayList<>());
        for (var p : list) {
            p.first().getAura().removeVisibility(p.second());
        }
        auraSeeMap.remove(perk.getDbmPlayer());
    }

    private void removeOtherAuras() {
        for (var s : perk.getDbmPlayer().getTrial().getSurvivors().stream()
                .filter(s -> !s.equals(perk.getDbmPlayer()))
                .toList()) {
            var list = auraSeeMap.getOrDefault(s, new ArrayList<>());
            for (var p : list) {
                p.first().getAura().removeVisibility(p.second());
            }
            auraSeeMap.remove(s);
        }
    }

    enum KillerAuraStatus {
        ALL,
        PERK_USER,
        NONE
    }
}
