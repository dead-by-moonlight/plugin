package dev.gyongyosi.dbm.api.interfaces.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.reason.AlertReason;

public interface KillerAlertEvent extends PlayerEvent, Cancellable {
    AlertReason getAlertReason();
}
