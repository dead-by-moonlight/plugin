package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import org.bukkit.event.Listener;

public final class CreatorEventHandlers implements Listener {
    private final DbmPlugin plugin;

    public CreatorEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }
}
