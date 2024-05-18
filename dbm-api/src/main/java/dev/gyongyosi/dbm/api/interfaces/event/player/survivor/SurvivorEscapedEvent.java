package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.EscapeMethodEnum;

public interface SurvivorEscapedEvent extends PlayerEvent {
    EscapeMethodEnum getEscapeMethod();
}
