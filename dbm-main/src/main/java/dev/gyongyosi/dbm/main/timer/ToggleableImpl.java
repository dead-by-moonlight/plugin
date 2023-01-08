package dev.gyongyosi.dbm.main.timer;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.timer.ToggleableEventManager;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;

public class ToggleableImpl implements Toggleable {
    private boolean isOn = false;
    private final boolean isTimer;
    private boolean isTurningOff = false;
    private boolean isTurningOn = false;

    public ToggleableImpl(boolean isTimer) {
        this.isTimer = isTimer;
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
            turnOn();
            for (Runnable r : ToggleableEventManager.getRunnables(this, TimerEventTypeEnum.ON)) {
                r.run();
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
            turnOff();
            for (Runnable r : ToggleableEventManager.getRunnables(this, TimerEventTypeEnum.OFF)) {
                r.run();
            }
            if (isOn()) {
                throw new IllegalStateException("BukkitCooldown is supposed to be off, but after executing the controllers' handlers, the cooldown is on.");
            }
            isTurningOff = false;
        } else
            throw new IllegalStateException("The BukkitCooldown is already turning off.");
        if (isTimer)
            tick();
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

    protected void turnOn() {
        isOn = true;
    }

    protected void turnOff() {
        isOn = false;
    }

    protected void tick() {
        for (Runnable r : ToggleableEventManager.getRunnables(this, TimerEventTypeEnum.TICK)) {
            r.run();
        }
    }
}
