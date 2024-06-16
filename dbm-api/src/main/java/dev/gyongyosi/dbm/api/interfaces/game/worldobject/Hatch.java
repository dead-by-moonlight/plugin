package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

public interface Hatch extends WorldObjectCore {

    /**
     * Reveals the location, "spawns" the Hatch block. Once the Hatch is revealed it cannot be hidden again.
     */
    void revealLocation();

    /**
     * Checks if this Hatch is open.
     *
     * @return True, if the Hatch is open.
     */
    boolean isOpen();

    /**
     * Opens or closes the Hatch.
     * @param open True if the Hatch should be open, false otherwise.
     */
    void setOpen(boolean open);
}
