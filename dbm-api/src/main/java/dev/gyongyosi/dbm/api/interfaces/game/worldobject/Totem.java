package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;

public interface Totem extends WorldObjectCore {
    /**
     * Checks if this Totem is a Hex Totem.
     *
     * @return True if it is a Hex Totem.
     */
    boolean isHex();

    /**
     * Checks if this Totem was already cleansed.
     *
     * @return True if a Survivor has cleansed this Totem.
     */
    boolean isCleansed();

    /**
     * Sets this Totem to a Hex Totem.
     *
     * @param perkCore The Perk this Totem belongs to.
     * @throws IllegalStateException If this Totem is already a Hex Totem or if it was already cleansed.
     */
    void setHex(PerkCore perkCore);

    /**
     * Sets this Totem to a Dull Totem, if it is not cleansed, and not a Dull Totem already. In other words, removes the Perk that it was assigned to.
     */
    void setDull();
}
