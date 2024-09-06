package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetInitialObsessionChanceEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetInitialObsessionChanceEventImpl extends ModifiablePlayerEventImpl implements GetInitialObsessionChanceEvent {
    public GetInitialObsessionChanceEventImpl(Survivor survivor) {
        super(survivor, 1d / survivor.getTrial().getSurvivors().size());
    }
}
