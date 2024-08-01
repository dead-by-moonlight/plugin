package dev.gyongyosi.dbm.spigot.command.admin;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandReload implements Executable {

    private final dev.gyongyosi.dbm.spigot.DbmPlugin plugin;

    public CommandReload(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        if (PermissionManager.hasAdminPermissions(player)) {
            plugin.reload();
            player.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_RELOAD));
        } else
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));

    }
}
