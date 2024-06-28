package dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.game.ExitGate;

public interface GetGateOpenSpeedEvent extends ConspicuousEvent, Modifiable, Cancellable {
    ExitGate getExitGate();
}
