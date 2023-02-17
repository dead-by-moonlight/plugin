package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

public interface Hatch extends WorldObject{
    /**
     * Checks if this Hatch is open.
     * @return True, if the Hatch is open.
     */
    boolean isOpen();

    /**
     * Returns how many times the Hatch was closed by the Killer. It is a non-negative integer.
     * @return How many times the Hatch was closed by the Killer, 0 if it has not been closed yet.
     */
    int getClosedAmount();


}
