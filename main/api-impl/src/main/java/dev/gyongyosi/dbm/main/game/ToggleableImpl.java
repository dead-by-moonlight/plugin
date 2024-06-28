package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.util.Pair;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ToggleableImpl implements Toggleable {
    private final boolean isTimer;
    private final long delay;
    private final long tick;
    private final Logger logger;
    private boolean isOn = false;
    private boolean isTurningOff = false;
    private boolean isTurningOn = false;
    private int id = 0;
    private long time;
    private boolean isWorking = true;

    private final Map<ToggleableEventTypeEnum, Map<Integer, Pair<Integer, Runnable>>> runnableMap = new EnumMap<>(ToggleableEventTypeEnum.class);

    ToggleableImpl(Logger logger, long delay) {
        this.isTimer = false;
        this.logger = logger;
        this.delay = delay;
        this.tick = 0;
        this.time = delay;
        init();
    }

    ToggleableImpl(Logger logger, long delay, long tick) {
        this.isTimer = true;
        this.logger = logger;
        this.delay = delay;
        this.tick = tick;
        this.time = delay;
        init();
    }

    private void init() {
        for (ToggleableEventTypeEnum value : ToggleableEventTypeEnum.values()) {
            runnableMap.put(value, new HashMap<>());
        }
    }

    public boolean tick() {
        time--;
        if (time <= 0) {
            if (!isTimer) {
                off();
                time = delay;
                return false;
            }
            time = tick;
            return true;
        }
        return false;
    }

    /**
     * Turns on the timer with the initialized values.
     *
     * @throws IllegalStateException if the timer wasn't initialized.
     */
    @Override
    public void on() {
        if (!isTurningOn) {
            isTurningOn = true;
            isOn = true;
            for (var p : getRunnableList(ToggleableEventTypeEnum.ON)) {
                try {
                    p.second().run();
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "An error occurred while running on timer events.", e);
                }
            }
            if (!isOn()) {
                throw new IllegalStateException("The timer was turned off in one of the on event handlers!");
            }
            isTurningOn = false;
        } else
            throw new IllegalStateException("An on event handler tried to turn on the timer again!");
    }

    /**
     * Turns off the cooldown.
     *
     * @throws IllegalStateException If the cooldown is on after executing this method, or another registered runnable tries to turn off the cooldown. (would result to StackOverFlowError)
     */
    @Override
    public void off() {
        if (!isTurningOff) {
            isTurningOff = true;
            isOn = false;
            for (var pair : getRunnableList(ToggleableEventTypeEnum.OFF)) {
                try {
                    pair.second().run();
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "An error occurred while running off timer events.", e);
                }
            }
            if (isOn()) {
                throw new IllegalStateException("ToggleableImpl is supposed to be off, but after executing the controllers' handlers, the cooldown is on.");
            }
            isTurningOff = false;
        } else
            throw new IllegalStateException("The ToggleableImpl is already turning off.");
    }

    /**
     * Checks if the Cooldown is running or not.
     *
     * @return True if the Cooldown is activated.
     */
    @Override
    public boolean isOn() {
        return isOn;
    }

    @Override
    public void reset() {
        time = delay;
    }

    @Override
    public List<Pair<Integer, Runnable>> getRunnableList(ToggleableEventTypeEnum type) {
        return runnableMap.get(type).values().stream().sorted(Comparator.comparing(Pair::first)).toList();
    }

    @Override
    public int addRunnable(ToggleableEventTypeEnum type, Runnable runnable, int priority) {
        Objects.requireNonNull(runnable);
        var list = runnableMap.get(type);
        if (list.containsKey(id))
            throw new IllegalStateException("ID calculation error.");
        list.put(id, new Pair<>(priority, runnable));
        return id++;
    }

    @Override
    public Runnable removeRunnable(int id) {
        for (ToggleableEventTypeEnum value : ToggleableEventTypeEnum.values()) {
            var map = runnableMap.get(value);
            var runnable = map.remove(id);
            if (runnable != null)
                return runnable.second();
        }
        return null;
    }

    @Override
    public boolean isTimer() {
        return isTimer;
    }
}
