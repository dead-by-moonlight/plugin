package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.SkillCheck;
import dev.gyongyosi.dbm.api.util.reason.SkillCheckReason;

public interface SkillCheckInitEvent extends PlayerEvent, Cancellable {
    SkillCheckReason getReason();

    SkillCheck getSkillCheck();
}
