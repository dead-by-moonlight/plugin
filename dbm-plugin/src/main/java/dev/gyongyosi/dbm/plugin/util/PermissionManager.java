package dev.gyongyosi.dbm.plugin.util;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple class for determining whether the Player has permissions to execute certain commands.
 */
public class PermissionManager {
    /**
     * Checks if the Player has DbM Player permissions.
     * @param player The Player
     * @return True if they have them.
     */
    public static boolean hasPlayerPermissions(Player player){
        return player.hasPermission("dbm.player") || player.hasPermission("dbm.creator") || player.hasPermission("dbm.admin");
    }

    /**
     * Checks if the Player has Creator permissions.
     * @param player The Player
     * @return True if they have them.
     */
    public static boolean hasCreatorPermissions(Player player){
        return player.hasPermission("dbm.creator") || player.hasPermission("dbm.admin");
    }

    /**
     * Checks if the Player has Admin permissions.
     * @param player The Player
     * @return True if they have them.
     */
    public static boolean hasAdminPermissions(Player player){
        return player.hasPermission("dbm.admin");
    }


    /**
     * Returns with a list of permissions the Player has.
     * @param player The Player
     * @return A list that might contain "admin", "creator" and "player". The list is empty if the Player has no permissions.
     */
    public static List<String> getPermissions(Player player) {
        List<String> list = new ArrayList<>();
        if (hasAdminPermissions(player))
            list.add("admin");
        if (hasCreatorPermissions(player))
            list.add("creator");
        if (hasPlayerPermissions(player))
            list.add("player");
        return list;
    }
}
