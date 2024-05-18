package dev.gyongyosi.dbm.plugin.compatibility;

import org.bukkit.Bukkit;

public class Compability {
    private Compability() {

    }

    public static boolean is116() {
        return Bukkit.getServer().getBukkitVersion().startsWith("1.16");
    }
}
