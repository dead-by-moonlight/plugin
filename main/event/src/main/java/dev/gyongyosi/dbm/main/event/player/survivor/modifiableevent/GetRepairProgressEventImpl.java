package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairProgressEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetRepairProgressEventImpl extends ModifiablePlayerEventImpl implements GetRepairProgressEvent {
    private static final double NORMAL_REPAIR_AMOUNT = 0.05;

    private final WorldObject<Generator> generator;
    private boolean playersDebuff = true;

    public GetRepairProgressEventImpl(Survivor survivor, WorldObject<Generator> generator) {
        super(survivor, NORMAL_REPAIR_AMOUNT);
        this.generator = generator;
    }

    @Override
    public WorldObject<Generator> getGenerator() {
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
