package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.SurvivorDieReasonEnum;

public interface SurvivorDiedEvent extends PlayerEvent {
    SurvivorDieReasonEnum getReason();
}
