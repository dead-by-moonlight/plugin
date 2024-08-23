package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.event.world.TotemPerkAddedEvent;
import dev.gyongyosi.dbm.api.event.world.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatus;
import dev.gyongyosi.dbm.api.game.perk.survivor.BoonCircleOfHealing;
import dev.gyongyosi.dbm.api.game.perk.survivor.BoonDarkTheory;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.*;

@SuppressWarnings("unused")
public class BoonDarkTheoryImpl implements BoonDarkTheory {
    @Inject
    private Perk<BoonDarkTheory> perk;

    private double percentage = 1;
    private long seconds = 4;

    private Totem totem = null;
    private final Map<DbmPlayer, Long> playersLinger = new HashMap<>();
    private final Map<DbmPlayer, UUID> effectIdMap = new HashMap<>();

    @EventHandler
    public void onStart(GameStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        var timer = e.getGame().createToggleableTimer(0, 20);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
        timer.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        timer.on();
    }

    private void onOff() {
        playersLinger.forEach((p, t)-> removePlayer(p));
        playersLinger.clear();
    }

    private void onTick() {
        playersLinger.replaceAll((p, t) -> totem.isInBoonRange(p.getLocation()) ? t : t - 1);
        var toRemove = playersLinger.entrySet().stream().filter(e -> e.getValue() == 0).toList();
        toRemove.forEach(e -> playersLinger.remove(e.getKey()));
        toRemove.forEach(e -> removePlayer(e.getKey()));
    }

    private void removePlayer(DbmPlayer player) {
        player.getStatusEffectOfType(Haste.class)
                .map(StatusEffect::getCore)
                .ifPresent(c -> {
                    var id = effectIdMap.remove(player);
                    if (id != null) {
                        c.removeBoost(id);
                    }
                });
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
            perk.getPerkItem().setStatus(PerkStatus.DISABLED);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (totem != null && e.getDbmPlayer() instanceof Survivor survivor && totem.isInBoonRange(e.getTo())) {
            playersLinger.put(survivor, seconds);
            if (!effectIdMap.containsKey(survivor) && totem.isInBoonRange(e.getTo())) {
                survivor.getStatusEffectOfType(Haste.class)
                        .ifPresent(h -> {
                            var id = h.getCore().addBoost(percentage, Long.MAX_VALUE);
                            effectIdMap.put(survivor, id);
                            h.on();
                        });

            }
        }
    }
}
