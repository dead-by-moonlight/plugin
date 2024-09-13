package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.killer.KillerBrokePalletEvent;
import dev.gyongyosi.dbm.api.event.player.killer.KillerHitEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Alert;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.UUID;

@SuppressWarnings("unused")
public class AlertImpl implements Alert {

    @Inject
    private Perk<Alert> perk;

    private Toggleable toggleable = null;

    private UUID uuid = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        long seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
    }

    private void onOff() {
        if (uuid != null) {
            perk.getDbmPlayer().getTrial().getKiller().ifPresent(k -> k.getAura().removeVisibility(uuid));
            uuid = null;
        }
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    public void onBreak(KillerBrokePalletEvent e) {
        activate(e.getTrial());
    }

    @EventHandler
    public void onDamage(KillerHitEvent e) {
        activate(e.getTrial());
    }

    private void activate(Trial trial) {
        if (uuid != null) {
            toggleable.off();
        }
        var optK = trial.getKiller();
        if (optK.isPresent()) {
            var optUUID = optK.get().getAura().setVisibility(getReason());
            if (optUUID.isPresent()) {
                uuid = optUUID.get();
                perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
                toggleable.on();
            }
        }
    }

    private AuraReason getReason() {
        return new AuraReasonBuilder().setDbmPlayer(perk.getDbmPlayer()).setPerk(perk).setVisibility(true).build();
    }
}
