package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import org.bukkit.event.Listener;

public final class KillerEventHandlers implements Listener {
    private final DbmPlugin plugin;

    public KillerEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }
}
