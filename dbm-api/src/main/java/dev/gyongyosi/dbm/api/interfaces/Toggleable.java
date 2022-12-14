package dev.gyongyosi.dbm.api.interfaces;

/**
 * Represents an object that can be turned on and off.
 */
public interface Toggleable {
    /**
     * Turns on the object.
     */
    void on();

    /**
     * Turns off the object.
     */
    void off();

    /**
     * Checks whether this object is turned on.
     * @return True if the object is turned on, false otherwise.
     */
    boolean isOn();
}
