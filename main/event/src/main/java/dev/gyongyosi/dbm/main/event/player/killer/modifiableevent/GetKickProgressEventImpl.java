package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetKickProgressEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetKickProgressEventImpl extends ModifiablePlayerEventImpl implements GetKickProgressEvent {

    public GetKickProgressEventImpl(Killer killer) {
        super(killer, 0.125);
    }
}
