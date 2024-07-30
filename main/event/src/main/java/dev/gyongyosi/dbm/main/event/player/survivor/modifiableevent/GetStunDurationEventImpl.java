package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetStunDurationEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetStunDurationEventImpl extends ModifiablePlayerEventImpl implements GetStunDurationEvent {
    public GetStunDurationEventImpl(Survivor survivor, int duration) {
        super(survivor, duration);
    }
}
