package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetScratchMarkDurationEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetScratchMarkDurationEventImpl extends ModifiablePlayerEventImpl implements GetScratchMarkDurationEvent {
    private static final int DURATION = 140;

    public GetScratchMarkDurationEventImpl(Survivor survivor) {
        super(survivor, DURATION);
    }
}
