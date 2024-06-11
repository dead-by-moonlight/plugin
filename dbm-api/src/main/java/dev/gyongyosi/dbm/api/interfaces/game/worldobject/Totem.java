package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;

import java.util.List;

public interface Totem extends WorldObjectCore {
    /**
     * Checks if this Totem is a Hex Totem.
     *
     * @return True if it is a Hex Totem.
     */
    boolean isHex();

    /**
     * Checks if this Totem is a Boon Totem.
     *
     * @return True if it is a Boon Totem.
     */
    boolean isBoon();

    /**
     * Checks if this Totem was already cleansed.
     *
     * @return True if a Survivor has cleansed this Totem.
     */
    boolean isCleansed();

    /**
     * Assigns this Totem a list of Perks. The Totem is going to become either a Hex or a Boon Totem, depending on the owner of the Perks.
     *
     * @param perks The Perk this Totem belongs to.
     * @throws IllegalStateException If this Totem already has a Perk or if it was already cleansed.
     */
    void setPerks(List<Perk<PerkCore>> perks);

    /**
     * Sets this Totem to a Dull Totem, if it is not cleansed, and not a Dull Totem already. In other words, removes the Perk that it was assigned to.
     */
    void setDull();
}
