package dev.gyongyosi.dbm.spigot.command;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple class for determining whether the Player has permissions to execute certain commands.
 */
public class PermissionManager {

    private static final String PLAYER_PERM = "dbm.player";
    private static final String CREATOR_PERM = "dbm.creator";
    private static final String ADMIN_PERM = "dbm.admin";

    private PermissionManager() {

    }

    /**
     * Checks if the Player has DbM Player permissions.
     *
     * @param player The Player
     * @return True if they have them.
     */
    public static boolean hasPlayerPermissions(Player player) {
        return player.hasPermission(PLAYER_PERM) || player.hasPermission(CREATOR_PERM) || player.hasPermission(ADMIN_PERM);
    }

    /**
     * Checks if the Player has Creator permissions.
     *
     * @param player The Player
     * @return True if they have them.
     */
    public static boolean hasCreatorPermissions(Player player) {
        return player.hasPermission(CREATOR_PERM) || player.hasPermission(ADMIN_PERM);
    }

    /**
     * Checks if the Player has Admin permissions.
     *
     * @param player The Player
     * @return True if they have them.
     */
    public static boolean hasAdminPermissions(Player player) {
        return player.hasPermission(ADMIN_PERM);
    }


    /**
     * Returns with a list of permissions the Player has.
     *
     * @param player The Player
     * @return A list that might contain "admin", "creator" and "player". The list is empty if the Player has no permissions.
     */
    public static List<String> getPermissions(Player player) {
        List<String> list = new ArrayList<>();
        if (hasAdminPermissions(player)) {
            list.add("admin");
            if (ClassManager.isClassLoaded("dev.gyongyosi.dbm.spigot.command.factory.TestCommandFactory")) {
                list.add("test");
            }
        }
        if (hasCreatorPermissions(player))
            list.add("creator");
        if (hasPlayerPermissions(player))
            list.add("player");
        return list;
    }
}
