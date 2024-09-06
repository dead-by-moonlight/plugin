package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetHealProgressEventImpl extends ModifiablePlayerEventImpl implements GetHealProgressEvent {
    private static final double STANDARD_HEAL_AMOUNT = 0.5;
    private final Survivor healed;

    public GetHealProgressEventImpl(Survivor healer, Survivor healed) {
        super(healer, STANDARD_HEAL_AMOUNT);
        this.healed = healed;
    }

    @Override
    public Survivor getHealed() {
        return healed;
    }

    @Override
    public DbmPlayer getConspicuousPlayer() {
        return getDbmPlayer();
    }
}
