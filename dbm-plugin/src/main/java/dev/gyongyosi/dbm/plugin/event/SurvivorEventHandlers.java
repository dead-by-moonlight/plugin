package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import org.bukkit.event.Listener;

public final class SurvivorEventHandlers implements Listener {
    private final DbmPlugin plugin;

    public SurvivorEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }
}
