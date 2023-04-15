package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.ModifiableEvent;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.main.event.PlayerEvent;

/**
 * Determines the Killer's Terror Radius.
 * Default value: 32
 */
public class GetKillerTerrorRadiusEvent extends PlayerEvent implements ModifiableEvent<Float> {

    private static final float TERROR_RADIUS = 32f;
    private float radius = TERROR_RADIUS;

    public GetKillerTerrorRadiusEvent(Killer killer) {
        super(killer);
    }

    @Override
    public Float getValue() {
        return radius;
    }

    @Override
    public void setValue(Float value) {
        radius = value;
    }
}
