package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetGateOpenSpeedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.ExitGate;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetGateOpenSpeedEventImpl extends ModifiablePlayerEventImpl implements GetGateOpenSpeedEvent {
    private static final int BASE_SPEED = 1;

    private final ExitGate exitGate;

    public GetGateOpenSpeedEventImpl(Survivor survivor, ExitGate exitGate) {
        super(survivor, BASE_SPEED);
        this.exitGate = exitGate;
    }

    @Override
    public ExitGate getExitGate() {
        return exitGate;
    }
}
