package dev.gyongyosi.dbm.plugin.command.admin;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandReload implements Executable {

    private final DbmPlugin plugin;

    public CommandReload(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        if (PermissionManager.hasAdminPermissions(player)) {
            plugin.reload();
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_RELOAD));
        } else
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));

    }
}
