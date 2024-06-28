package dev.gyongyosi.dbm.api.game.player;

import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.api.game.reason.Reason;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;

import java.util.Optional;

public interface Survivor extends DbmPlayer {

    boolean isSprinting();

    Health getHealth();

    Optional<Item<ItemCore>> getItem();

    /**
     * Sets the Survivor's Item.
     *
     * @param item Survivor's new Item
     */
    void setItem(Item<ItemCore> item);

    boolean isItemInHands();

    void escape(EscapeReasonEnum method);

    boolean canInteract();

    Optional<SkillCheck> getSkillCheck();

    void showSkillCheck(SkillCheck skillCheck);

    void damage();

    void startHeal(Survivor other);

    void stopHeal(Survivor other);

    /**
     * Stuns the Killer
     *
     * @param duration   The duration in ticks. <code>GetStunDurationEvent</code> and <code>StunnedKillerEvent</code> gets called here.
     * @param stunReason The reason for the stun.
     */
    void stun(int duration, Reason stunReason);
}
