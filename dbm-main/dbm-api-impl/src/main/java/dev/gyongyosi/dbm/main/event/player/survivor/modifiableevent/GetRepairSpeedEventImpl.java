package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetRepairSpeedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetRepairSpeedEventImpl extends ModifiablePlayerEventImpl implements GetRepairSpeedEvent {
    private static final double NORMAL_REPAIR_AMOUNT = 0.1125;

    private final Generator generator;
    private boolean playersDebuff = true;

    public GetRepairSpeedEventImpl(Survivor survivor, Generator generator) {
        super(survivor, NORMAL_REPAIR_AMOUNT);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }

    @Override
    public boolean getPlayersDebuff() {
        return playersDebuff;
    }

    @Override
    public void setPlayersDebuff(boolean playersDebuff) {
        this.playersDebuff = playersDebuff;
    }
}
