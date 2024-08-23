package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealSpeedEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.event.world.TotemPerkAddedEvent;
import dev.gyongyosi.dbm.api.event.world.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.game.item.Medkit;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatus;
import dev.gyongyosi.dbm.api.game.perk.survivor.BoonCircleOfHealing;
import dev.gyongyosi.dbm.api.game.perk.survivor.BoonShadowStep;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.*;

@SuppressWarnings("unused")
public class BoonCircleOfHealingImpl implements BoonCircleOfHealing {

    private static final Map<UUID, BoonCircleOfHealingImpl> ID_MAP = new HashMap<>();

    @Inject
    private Perk<BoonCircleOfHealing> perk;

    private double percentage = 1;

    private Totem totem = null;
    private final Map<DbmPlayer, List<UUID>> auraMap = new HashMap<>();

    @EventHandler
    public void onStart(GameStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
    }

    @EventHandler
    public void onAddTotem(TotemPerkAddedEvent e) {
        if (e.getPerk().equals(perk)) {
            totem = e.getTotem().getCore();
            perk.getPerkItem().setStatus(PerkStatus.ENABLED);
        }
    }

    @EventHandler
    public void onRemoveTotem(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk)) {
            totem = null;
            auraMap.forEach((player, uuids) -> uuids.forEach(id -> player.getAura().removeVisibility(id)));
            auraMap.clear();
            perk.getPerkItem().setStatus(PerkStatus.DISABLED);
            for (var id : e.getGame().getSurvivors().stream().map(Survivor::getId).toList()) {
                var instance = ID_MAP.get(id);
                if (instance == this)
                    ID_MAP.remove(id);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (totem != null) {
            if (totem.isInBoonRange(e.getTo())) {
                ID_MAP.put(e.getDbmPlayer().getId(), this);
                if (!auraMap.containsKey(e.getDbmPlayer()) && (e.getDbmPlayer() instanceof Survivor s) && s.getHealth().getState() == HealthStateEnum.INJURED) {
                    addPlayer(e.getDbmPlayer());
                }
            } else {
                var perkInstance = ID_MAP.get(e.getDbmPlayer().getId());
                if (perkInstance == this) {
                    ID_MAP.remove(e.getDbmPlayer().getId());
                }
                if (auraMap.containsKey(e.getDbmPlayer()))
                    removePlayer(e.getDbmPlayer());
            }
        }
    }

    @EventHandler
    public void onHeal(GetHealSpeedEvent e) {
        if (!e.isSelfHeal() && ID_MAP.containsKey(e.getDbmPlayer().getId()) && e.getDbmPlayer() instanceof Survivor s) {
            var optI = s.getItem();
            if (optI.isEmpty() || !(optI.get().getCore() instanceof Medkit) || !s.isItemInHands() || !optI.get().isUsable()) {
                e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
            }
        }
    }

    @EventHandler
    public void onNotInjured(HealthStateChangedEvent e) {
        if (e.getFrom() == HealthStateEnum.INJURED && auraMap.containsKey(e.getDbmPlayer())) {
            removePlayer(e.getDbmPlayer());
        }
    }

    private void addPlayer(DbmPlayer player) {
        var otherSurvivors = player.getGame().getSurvivors().stream()
                .filter(s -> !s.equals(player))
                .toList();
        List<UUID> ids = new ArrayList<>();
        for (var survivor : otherSurvivors) {
            player.getAura().setVisibility(createReason(survivor)).ifPresent(ids::add);
        }
        auraMap.put(player, ids);
    }

    private void removePlayer(DbmPlayer player) {
        var list = auraMap.remove(player);
        list.forEach(id -> player.getAura().removeVisibility(id));
    }

    private AuraReason createReason(DbmPlayer player) {
        return new AuraReasonBuilder().setDbmPlayer(player).setPerk(perk).setVisibility(true).build();
    }
}
