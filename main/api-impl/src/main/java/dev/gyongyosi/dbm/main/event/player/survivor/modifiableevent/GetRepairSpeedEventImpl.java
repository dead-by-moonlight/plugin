package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairSpeedEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetRepairSpeedEventImpl extends ModifiablePlayerEventImpl implements GetRepairSpeedEvent {
    private static final double NORMAL_REPAIR_AMOUNT = 0.05;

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

    @Override
    public DbmPlayer getConspicuousPlayer() {
        return getDbmPlayer();
    }
}
