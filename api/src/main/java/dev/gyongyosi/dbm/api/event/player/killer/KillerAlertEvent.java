package dev.gyongyosi.dbm.api.event.player.killer;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.reason.AlertReason;

public interface KillerAlertEvent extends PlayerEvent, Cancellable {
    AlertReason getAlertReason();
}
