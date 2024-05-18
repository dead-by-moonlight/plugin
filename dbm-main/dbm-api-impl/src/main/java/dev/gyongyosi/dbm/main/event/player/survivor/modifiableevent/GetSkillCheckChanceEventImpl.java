package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetSkillCheckChanceEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.reason.SkillCheckReason;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetSkillCheckChanceEventImpl extends ModifiablePlayerEventImpl implements GetSkillCheckChanceEvent {

    private final SkillCheckReason reason;

    public GetSkillCheckChanceEventImpl(Survivor survivor, SkillCheckReason reason, double baseNumber) {
        super(survivor, baseNumber);
        this.reason = reason;
    }

    @Override
    public SkillCheckReason getReason() {
        return reason;
    }
}
