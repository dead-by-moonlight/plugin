package dev.gyongyosi.dbm.api.interfaces.player;

import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.util.reason.Reason;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;

import java.util.Optional;

public interface Survivor extends DbmPlayer{
    Optional<Item> getItem();
    boolean isHoldingItem();
    HealthStateEnum getState();
    void escape();
    boolean canInteract();
    /**
     * Stuns the Killer
     * @param duration The duration in ticks. <code>GetStunDurationEvent</code> and <code>StunnedKillerEvent</code> gets called here.
     * @param stunReason The reason for the stun.
     * */
    public void stun(int duration, Reason stunReason);
}
