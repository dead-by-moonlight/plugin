package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent.GetKickSpeedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetKickSpeedEventImpl extends ModifiablePlayerEventImpl implements GetKickSpeedEvent {
    private static final double SPEED = 0.125;

    public GetKickSpeedEventImpl(Killer killer) {
        super(killer, SPEED);
    }
}
