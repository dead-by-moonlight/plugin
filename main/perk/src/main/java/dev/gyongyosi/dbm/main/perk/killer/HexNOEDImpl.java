package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.ExitGatesPoweredEvent;
import dev.gyongyosi.dbm.api.event.global.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.killer.KillerAboutToHitEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.HexNOED;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exposed;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.*;

@SuppressWarnings("unused")
public class HexNOEDImpl implements HexNOED {

    @Inject
    private Perk<PerkCore> perk;

    @Inject
    private double percentage = 0.04;

    private double rangeMin = 4;
    private double rangeMax = 24;
    private long rangeSeconds = 30;

    private UUID boostId = null;
    private boolean revealed = false;
    private long secondsPassed = 0;
    private WorldObject<Totem> totem = null;

    private final Map<Survivor, UUID> auras = new HashMap<>();

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        rangeMin = ((Number) perk.getConfig().get("range.min")).doubleValue();
        rangeMax = ((Number) perk.getConfig().get("range.max")).doubleValue();
        rangeSeconds = ((Number) perk.getConfig().get("range.seconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onExitGate(ExitGatesPoweredEvent e) {
        var dullTotems = new ArrayList<>(e.getTrial().getArena().getWorldObjectsOfType(Totem.class).stream()
                .filter(t -> !t.getCore().isHex() && !t.getCore().isCleansed() && !t.getCore().isBoon())
                .toList());
        if (!dullTotems.isEmpty()) {
            Collections.shuffle(dullTotems);
            totem = dullTotems.getFirst();
            totem.getCore().setPerks(List.of(perk));
            var optH = perk.getDbmPlayer().getStatusEffectOfType(Haste.class);
            if (optH.isPresent()) {
                var haste = optH.get();
                boostId = haste.getCore().addBoost(percentage, Long.MAX_VALUE);
            }

            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    // Reveal the perk only after earlier hit handlers have had a chance to cancel.
    @EventHandler(ignoreCancelled = true, priority = Integer.MIN_VALUE)
    public void onAboutToHit(KillerAboutToHitEvent e) {
        if (!e.isCancelled() && perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED && !revealed) {
            e.getTrial().getSurvivors().stream()
                    .filter(s -> s.getHealth().getState().isInGame())
                    .forEach(s -> s.getStatusEffectOfType(Exposed.class).ifPresent(StatusEffect::on));

            var auraToggleable = e.getTrial().createToggleableTimer(0, 20);
            auraToggleable.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
            auraToggleable.on();
            revealed = true;
        }
    }

    private void onTick() {
        secondsPassed = Math.min(secondsPassed + 1, rangeSeconds);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (revealed && e.getDbmPlayer() instanceof Survivor s) {
            if (e.getTo().distance(totem.getBlockCoordinate().toPosition()) < getRange() && !auras.containsKey(s)) {
                var optA = totem.getAura().setVisibility(createReason(e.getDbmPlayer()));
                optA.ifPresent(id -> auras.put(s, id));
            }
            else if (e.getTo().distance(totem.getBlockCoordinate().toPosition()) >= getRange() && auras.containsKey(s)) {
                totem.getAura().removeVisibility(auras.remove(s));
            }
        }
    }

    private AuraReason createReason(DbmPlayer player) {
        return new AuraReasonBuilder().setDbmPlayer(player).setPerk(perk).setVisibility(true).build();
    }

    private double getRange() {
        return rangeMin + (rangeMax - rangeMin) * ((double) secondsPassed / (double) rangeSeconds);
    }

    @EventHandler
    public void onCleanse(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk)) {
            var optH = perk.getDbmPlayer().getStatusEffectOfType(Haste.class);
            optH.ifPresent(h -> h.getCore().removeBoost(boostId));

            e.getTrial().getSurvivors().forEach(
                    s -> s.getStatusEffectOfType(Exposed.class).ifPresent(StatusEffect::off)
            );

            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }
}
