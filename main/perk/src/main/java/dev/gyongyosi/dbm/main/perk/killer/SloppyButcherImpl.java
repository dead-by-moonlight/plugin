package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.killer.KillerHitEvent;
import dev.gyongyosi.dbm.api.event.statuseffect.modifiableevent.GetHaemorrhagePercentageEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.SloppyButcher;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Haemorrhage;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Mangled;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
public class SloppyButcherImpl implements SloppyButcher {
    @Inject
    private Perk<SloppyButcher> perk;

    private final Set<DbmPlayer> players = new HashSet<>();
    private final Map<DbmPlayer, Toggleable> toggleableMap = new HashMap<>();

    private long seconds = 90;
    private double haemorrhagePercentage = 0.25;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number)perk.getConfig().get("seconds")).longValue();
        haemorrhagePercentage = ((Number)perk.getConfig().get("haemorrhagePercentage")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onHaemorrhage(GetHaemorrhagePercentageEvent e) {
        if (players.contains(e.getDbmPlayer())) {
            e.addOperation(MathOperationEnum.ADD, haemorrhagePercentage);
        }
    }

    @EventHandler
    public void onHit(KillerHitEvent e) {
        DbmPlayer player = e.getHitSurvivor();
        var toggleable = toggleableMap.get(player);
        if (toggleable != null) {
            toggleable.reset();
        } else {
            toggleable = e.getTrial().createToggleable(seconds * 20);
            toggleable.addRunnable(ToggleableEventTypeEnum.OFF, () -> removePlayer(player));
            toggleableMap.put(player, toggleable);
            players.add(player);
            toggleable.on();
        }
        player.getStatusEffectOfType(Haemorrhage.class).ifPresent(h -> h.on(seconds * 20));
        player.getStatusEffectOfType(Mangled.class).ifPresent(h -> h.on(seconds * 20));
    }

    private void removePlayer(DbmPlayer player) {
        toggleableMap.remove(player);
        players.remove(player);
    }
}
