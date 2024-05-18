package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;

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

    List<Pair<Integer, Runnable>> getRunnableList(TimerEventTypeEnum type);

    int addRunnable(TimerEventTypeEnum type, Runnable runnable, int priority);

    default int addRunnable(TimerEventTypeEnum type, Runnable runnable) {
        return addRunnable(type, runnable, 0);
    }

    Runnable removeRunnable(int id);
}
