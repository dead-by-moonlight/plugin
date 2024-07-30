package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.killer.KillerBrokePalletEvent;
import dev.gyongyosi.dbm.api.event.player.killer.KillerHitEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatus;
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
    public void onStart(GameStartedEvent e) {
        long seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatus.READY);
        toggleable = e.getGame().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
    }

    private void onOff() {
        if (uuid != null) {
            perk.getDbmPlayer().getGame().getKiller().ifPresent(k -> k.getAura().removeVisibility(uuid));
            uuid = null;
        }
        perk.getPerkItem().setStatus(PerkStatus.READY);
    }

    @EventHandler
    public void onBreak(KillerBrokePalletEvent e) {
        activate(e.getGame());
    }

    @EventHandler
    public void onDamage(KillerHitEvent e) {
        activate(e.getGame());
    }

    private void activate(Game game) {
        if (uuid != null) {
            toggleable.off();
        }
        var optK = game.getKiller();
        if (optK.isPresent()) {
            var optUUID = optK.get().getAura().setVisibility(getReason());
            if (optUUID.isPresent()) {
                uuid = optUUID.get();
                perk.getPerkItem().setStatus(PerkStatus.ENABLED);
                toggleable.on();
            }
        }
    }

    private AuraReason getReason() {
        return new AuraReasonBuilder().setDbmPlayer(perk.getDbmPlayer()).setPerk(perk).setVisibility(true).build();
    }
}
