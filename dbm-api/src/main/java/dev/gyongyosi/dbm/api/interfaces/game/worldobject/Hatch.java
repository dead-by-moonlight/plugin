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
     * Returns how many times the Hatch was closed by the Killer. It is a non-negative integer.
     *
     * @return How many times the Hatch was closed by the Killer, 0 if it has not been closed yet.
     */
    int getClosedAmount();




}
