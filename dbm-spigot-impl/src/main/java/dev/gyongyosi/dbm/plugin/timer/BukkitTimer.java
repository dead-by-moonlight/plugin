package dev.gyongyosi.dbm.plugin.timer;

import dev.gyongyosi.dbm.main.timer.ToggleableImpl;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Objects;

/**
 * Represents a Cooldown / Timer that uses Bukkit's scheduler.
 */
public final class BukkitTimer extends ToggleableImpl {

    private BukkitTask task;
    private final JavaPlugin plugin;
    private final long delay;
    private long timerPeriod = 0;

    /**
     * Creates a BukkitTimer which ticks once after the specified amount of time units have passed then turns itself off.
     *
     * @param plugin The plugin which created this BukkitTimer.
     * @param time   The time after which the timer will tick and then turn itself off.
     */
    public BukkitTimer(JavaPlugin plugin, long time) {
        super(false);
        this.plugin = Objects.requireNonNull(plugin);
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
        super(true);
        this.plugin = Objects.requireNonNull(plugin);
        this.delay = delay;
        this.timerPeriod = tick;
    }

    @Override
    protected void turnOn() {
        if (task != null)
            task.cancel();
        if (timerPeriod == 0)
            task = Bukkit.getScheduler().runTaskLater(plugin, this::tick, delay);
        else
            task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, delay, timerPeriod);
    }

    @Override
    protected void turnOff() {
        if (task != null) {
            task.cancel();
            task = null;
        }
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
}