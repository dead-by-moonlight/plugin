package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetInitialObsessionEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetInitialObsessionEventImpl extends ModifiablePlayerEventImpl implements GetInitialObsessionEvent {
    public GetInitialObsessionEventImpl(Survivor survivor) {
        super(survivor, 100d / (survivor.getTrial().getSurvivors().size() * 100d));
    }
}
