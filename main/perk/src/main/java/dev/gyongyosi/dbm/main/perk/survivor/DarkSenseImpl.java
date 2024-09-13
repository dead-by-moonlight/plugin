package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.GeneratorCompletedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.DarkSense;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
public class DarkSenseImpl implements DarkSense {

    @Inject
    private Perk<DarkSense> perk;

    private double range = 24;
    private Toggleable toggleable = null;

    private final List<UUID> auraIds = new ArrayList<>();

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        long seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    private void onOff() {
        auraIds.forEach(id -> perk.getDbmPlayer().getTrial().getKiller().ifPresent(k -> k.getAura().removeVisibility(id)));
        auraIds.clear();
    }

    @EventHandler
    public void onGenerator(GeneratorCompletedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED) {
            var optK = e.getTrial().getKiller();
            if (optK.isPresent()) {
                var killer = optK.get();
                if (e.getDbmPlayer().equals(killer) && e.getTo().distance(perk.getDbmPlayer().getLocation()) <= range) {
                    var optId = killer.getAura().setVisibility(new AuraReasonBuilder().setPerk(perk).setDbmPlayer(perk.getDbmPlayer()).setVisibility(true).build());
                    optId.ifPresent(auraIds::add);
                    toggleable.on();
                    perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
                }
            }
        }
    }
}
