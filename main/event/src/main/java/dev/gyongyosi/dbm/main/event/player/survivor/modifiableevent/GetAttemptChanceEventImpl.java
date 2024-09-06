package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetAttemptChanceEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetAttemptChanceEventImpl extends ModifiablePlayerEventImpl implements GetAttemptChanceEvent {
    public GetAttemptChanceEventImpl(Survivor survivor) {
        super(survivor, 0.04);
    }
}
