package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.SkillCheckInitEvent;
import dev.gyongyosi.dbm.api.interfaces.game.SkillCheck;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.reason.SkillCheckReason;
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
