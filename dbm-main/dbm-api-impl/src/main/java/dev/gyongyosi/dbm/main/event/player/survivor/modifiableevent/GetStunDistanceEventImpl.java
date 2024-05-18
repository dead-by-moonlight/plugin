package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetStunDistanceEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetStunDistanceEventImpl extends ModifiablePlayerEventImpl implements GetStunDistanceEvent {
    private static final double STUN_DISTANCE = 2;

    public GetStunDistanceEventImpl(Survivor survivor) {
        super(survivor, STUN_DISTANCE);
    }
}
