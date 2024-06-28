package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReason;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;

public interface SkillCheckInitEvent extends PlayerEvent, Cancellable {
    SkillCheckReason getReason();

    SkillCheck getSkillCheck();
}
