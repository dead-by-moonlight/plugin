package dev.gyongyosi.dbm.plugin.timer.effect;

import dev.gyongyosi.dbm.api.timer.ToggleableEventManager;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import dev.gyongyosi.dbm.plugin.timer.BukkitTimer;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class
TickableBukkitTimer {

    private final BukkitTimer timer;

    public TickableBukkitTimer(JavaPlugin plugin, long delay, long tick) {
        timer = new BukkitTimer(plugin, delay, tick);
        ToggleableEventManager.addRunnable(timer, TimerEventTypeEnum.TICK, this::tick);
    }

    public BukkitTimer getTimer() {
        return timer;
    }

    protected abstract void tick();
}
