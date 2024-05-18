package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent.GetKillerTerrorRadiusEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

/**
 * Determines the Killer's Terror Radius.
 * Default value: 32
 */
public class GetKillerTerrorRadiusEventImpl extends ModifiablePlayerEventImpl implements GetKillerTerrorRadiusEvent {

    private static final float TERROR_RADIUS = 32f;

    public GetKillerTerrorRadiusEventImpl(Killer killer) {
        super(killer, TERROR_RADIUS);
    }
}
