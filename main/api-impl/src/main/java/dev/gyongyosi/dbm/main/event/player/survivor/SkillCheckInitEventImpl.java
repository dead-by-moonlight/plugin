package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SkillCheckInitEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReason;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class SkillCheckInitEventImpl extends CancellablePlayerEventImpl implements SkillCheckInitEvent {
    private final SkillCheckReason reason;
    private final SkillCheck skillCheck;

    public SkillCheckInitEventImpl(Survivor survivor, SkillCheckReason reason, SkillCheck skillCheck) {
        super(survivor);
        this.reason = reason;
        this.skillCheck = skillCheck;
    }

    @Override
    public SkillCheckReason getReason() {
        return reason;
    }

    @Override
    public SkillCheck getSkillCheck() {
        return skillCheck;
    }
}
