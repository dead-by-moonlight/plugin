package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.util.reason.AlertReason;
import dev.gyongyosi.dbm.main.event.PlayerEvent;

public class KillerAlertEvent extends PlayerEvent {
    private final AlertReason alertReason;
    public KillerAlertEvent(Killer killer, AlertReason alertReason) {
        super(killer);
        this.alertReason = alertReason;
    }

    public AlertReason getAlertReason() {
        return alertReason;
    }
}
