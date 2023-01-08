package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class CommandHelp implements Executable {
    private final DbmPlugin plugin;

    public CommandHelp(DbmPlugin plugin){
        this.plugin = plugin;
    }
    @Override
    public void execute(CommandSender sender) {
        sender.sendMessage((LanguageManager.convertListToMultilineString(LanguageHelper.getStringList("core.commands.help")))
                .replaceAll("dbm", ChatColor.GREEN + "dbm" + ChatColor.YELLOW)
                .replaceAll("admin", ChatColor.RED + "admin" + ChatColor.YELLOW)
                .replaceAll("<", ChatColor.WHITE + "<" + ChatColor.GRAY)
                .replaceAll(">", ChatColor.WHITE + ">" + ChatColor.YELLOW)
                .replaceAll("--", ChatColor.WHITE + "--"));
    }
}
