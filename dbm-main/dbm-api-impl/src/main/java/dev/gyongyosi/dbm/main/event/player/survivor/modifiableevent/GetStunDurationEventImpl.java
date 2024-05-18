package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetStunDurationEvent;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

public class GetStunDurationEventImpl extends ModifiablePlayerEventImpl implements GetStunDurationEvent {
    public GetStunDurationEventImpl(SurvivorImpl survivorImpl, int duration) {
        super(survivorImpl, duration);
    }
}
