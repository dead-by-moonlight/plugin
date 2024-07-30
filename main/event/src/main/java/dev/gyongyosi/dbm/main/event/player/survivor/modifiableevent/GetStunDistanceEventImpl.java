package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetStunDistanceEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetStunDistanceEventImpl extends ModifiablePlayerEventImpl implements GetStunDistanceEvent {
    private static final double STUN_DISTANCE = 1.5;

    public GetStunDistanceEventImpl(Survivor survivor) {
        super(survivor, STUN_DISTANCE);
    }
}
