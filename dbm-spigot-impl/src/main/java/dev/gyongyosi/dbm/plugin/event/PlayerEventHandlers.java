package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import org.bukkit.Material;
import org.bukkit.event.Listener;

import java.util.HashSet;
import java.util.Set;

public final class PlayerEventHandlers implements Listener {
    private final DbmPlugin plugin;
    private final Set<Material> liquids = new HashSet<>();

    public PlayerEventHandlers(DbmPlugin plugin){
        this.plugin = plugin;
        liquids.add(Material.WATER);
        liquids.add(Material.LAVA);
    }
}
