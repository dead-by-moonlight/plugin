package dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReason;

public interface GetSkillCheckChanceEvent extends PlayerEvent, Modifiable {
    SkillCheckReason getReason();
}
