package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetGateOpenSpeedEvent;
import dev.gyongyosi.dbm.api.game.ExitGate;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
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

    @Override
    public DbmPlayer getConspicuousPlayer() {
        return getDbmPlayer();
    }
}
