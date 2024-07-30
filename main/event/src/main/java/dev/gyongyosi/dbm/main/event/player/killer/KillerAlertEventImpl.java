package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerAlertEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.reason.AlertReason;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class KillerAlertEventImpl extends CancellablePlayerEventImpl implements KillerAlertEvent {
    private final AlertReason alertReason;

    public KillerAlertEventImpl(Killer killer, AlertReason alertReason) {
        super(killer);
        this.alertReason = alertReason;
    }

    @Override
    public AlertReason getAlertReason() {
        return alertReason;
    }
}
