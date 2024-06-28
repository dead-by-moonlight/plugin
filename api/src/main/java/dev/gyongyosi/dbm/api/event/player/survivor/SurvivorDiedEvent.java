package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.reason.DeathReasonEnum;

public interface SurvivorDiedEvent extends PlayerEvent {
    DeathReasonEnum getReason();
}
