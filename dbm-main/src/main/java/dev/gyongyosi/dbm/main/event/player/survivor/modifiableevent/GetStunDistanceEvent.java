package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.ModifiableEvent;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEvent;

public class GetStunDistanceEvent extends PlayerEvent implements ModifiableEvent<Double> {
    static final double STUN_DISTANCE = 2;
    private double distance = STUN_DISTANCE;

    public GetStunDistanceEvent(Survivor survivor) {
        super(survivor);
    }

    @Override
    public Double getValue() {
        return distance;
    }

    @Override
    public void setValue(Double value) {
        distance = value;
    }
}
