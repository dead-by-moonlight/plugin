package dev.gyongyosi.dbm.api.game.toggleable;

import dev.gyongyosi.dbm.api.util.Pair;

import java.util.List;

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
     *
     * @return True if the object is turned on, false otherwise.
     */
    boolean isOn();

    /**
     * Resets the objects inner clock.
     * The time is set to the <code>delay</code> value.
     */
    void reset();

    boolean isTimer();

    List<Pair<Integer, Runnable>> getRunnableList(ToggleableEventTypeEnum type);

    int addRunnable(ToggleableEventTypeEnum type, Runnable runnable, int priority);

    default int addRunnable(ToggleableEventTypeEnum type, Runnable runnable) {
        return addRunnable(type, runnable, 0);
    }

    Runnable removeRunnable(int id);
}
