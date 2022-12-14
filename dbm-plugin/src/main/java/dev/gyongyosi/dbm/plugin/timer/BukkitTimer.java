package dev.gyongyosi.dbm.plugin.timer;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.timer.ToggleableEventManager;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Represents a Cooldown / Timer that uses Bukkit's scheduler.
 */
public final class BukkitTimer implements Toggleable {

    private BukkitTask task;
    private final JavaPlugin plugin;
    private final long delay;
    private long timerPeriod = 0;

    private boolean isTurningOff = false;
    private boolean isTurningOn = false;

    /**
     * Creates a BukkitTimer which ticks once after the specified amount of time units have passed then turns itself off.
     *
     * @param plugin The plugin which created this BukkitTimer.
     * @param time   The time after which the timer will tick and then turn itself off.
     */
    public BukkitTimer(JavaPlugin plugin, long time) {
        this.plugin = plugin;
        this.delay = time;
    }

    /**
     * Creates a BukkitTimer which ticks once after the specified amount of time units have passed then it will keep doing that until turned off.
     *
     * @param plugin The plugin which created this BukkitTimer.
     * @param delay  The time after which the timer will tick and then turn itself off.
     * @param tick   The time after which the timer will tick and then turn itself off.
     */
    public BukkitTimer(JavaPlugin plugin, long delay, long tick) {
        this.plugin = plugin;
        this.delay = delay;
        this.timerPeriod = tick;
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
            if (task != null)
                task.cancel();
            if (timerPeriod == 0)
                task = Bukkit.getScheduler().runTaskLater(plugin, this::tick, delay);
            else
                task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, delay, timerPeriod);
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
            if (task != null) {
                task.cancel();
                task = null;
            }
            for (Runnable r : ToggleableEventManager.getRunnables(this, TimerEventTypeEnum.OFF)) {
                r.run();
            }
            if (isOn()) {
                throw new IllegalStateException("BukkitCooldown is supposed to be off, but after executing the controllers' handlers, the cooldown is on.");
            }
            isTurningOff = false;
        } else
            throw new IllegalStateException("The BukkitCooldown is already turning off.");
    }

    /**
     * Checks if the Cooldown is running or not.
     *
     * @return True if the Cooldown is activated.
     */
    @Override
    public boolean isOn() {
        return task != null;
    }

    private void tick() {
        for (Runnable r : ToggleableEventManager.getRunnables(this, TimerEventTypeEnum.TICK)) {
            r.run();
        }
        if (timerPeriod == 0) {
            off();
        }
    }
}