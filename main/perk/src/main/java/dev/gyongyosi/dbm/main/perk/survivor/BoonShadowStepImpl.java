package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.aura.AddAuraReasonEvent;
import dev.gyongyosi.dbm.api.event.global.TotemPerkAddedEvent;
import dev.gyongyosi.dbm.api.event.global.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetScratchMarkDurationEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.BoonShadowStep;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BoonShadowStepImpl implements BoonShadowStep {

    @Inject
    private Perk<BoonShadowStep> perk;

    private Totem totem = null;

    private long seconds = 4;

    private final Set<DbmPlayer> inRangePlayers = new HashSet<>();
    private final Map<DbmPlayer, Long> playersLinger = new HashMap<>();

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        var timer = e.getTrial().createToggleableTimer(0, 20);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
        timer.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        timer.on();
    }

    private void onOff() {
        playersLinger.clear();
    }

    private void onTick() {
        playersLinger.replaceAll((p, t) -> totem.isInBoonRange(p.getLocation()) ? t : t - 1);
        var toRemove = playersLinger.entrySet().stream().filter(e -> e.getValue() == 0).toList();
        toRemove.forEach(e -> playersLinger.remove(e.getKey()));
    }

    @EventHandler
    public void onAddTotem(TotemPerkAddedEvent e) {
        if (e.getPerk().equals(perk)) {
            totem = e.getTotem().getCore();
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void onRemoveTotem(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk)) {
            totem = null;
            inRangePlayers.clear();
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }

    @EventHandler
    public void onScratchMark(GetScratchMarkDurationEvent e) {
        if (totem != null && (inRangePlayers.contains(e.getDbmPlayer()) || playersLinger.containsKey(e.getDbmPlayer()))) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onAura(AddAuraReasonEvent e) {
        if (totem != null && e.getPlayer() != null && (inRangePlayers.contains(e.getPlayer()) || playersLinger.containsKey(e.getPlayer()))) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (totem != null && e.getDbmPlayer() instanceof Survivor s) {
            if (totem.isInBoonRange(e.getFrom()) && !totem.isInBoonRange(e.getTo())) {
                inRangePlayers.remove(e.getDbmPlayer());
                s.calculateScratchMarkDuration();
            } else if (totem.isInBoonRange(e.getTo())) {
                inRangePlayers.add(e.getDbmPlayer());
                playersLinger.put(e.getDbmPlayer(), seconds);
                s.calculateScratchMarkDuration();
            }
        }
    }
}
