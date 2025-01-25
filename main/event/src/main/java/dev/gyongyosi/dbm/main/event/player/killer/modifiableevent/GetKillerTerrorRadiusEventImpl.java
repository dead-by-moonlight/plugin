package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetKillerTerrorRadiusEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

/**
 * Determines the Killer's Terror Radius.
 * Default value: 32
 */
public class GetKillerTerrorRadiusEventImpl extends ModifiablePlayerEventImpl implements GetKillerTerrorRadiusEvent {
    public GetKillerTerrorRadiusEventImpl(DbmPlayer player) {
        super(player, 32);
    }
}
