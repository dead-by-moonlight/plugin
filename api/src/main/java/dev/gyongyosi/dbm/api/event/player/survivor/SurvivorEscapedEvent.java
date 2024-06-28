package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;

public interface SurvivorEscapedEvent extends PlayerEvent {
    EscapeReasonEnum getEscapeMethod();
}
