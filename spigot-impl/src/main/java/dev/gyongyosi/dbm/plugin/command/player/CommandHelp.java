package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class CommandHelp implements Executable {
    public static final String HELP_TEXT = """
            §aHere are the available commands:
            /dbm -- The base command
            /dbm help -- This menu
            /dbm list <arenas/perks/items> -- Gives you a list of the Arenas/Perks/Items
            /dbm play -- Joins the Arena with the most Players that is not full
            /dbm join <arenaname> -- Joins the specified Arena
            /dbm leave -- Leave from the Arena/Game
            /dbm stats <arena/player> <arenaname/playername> -- Gives you some statistics about the Arena / the amount of Bloodpoints the Player has
            /dbm <create/edit> <arenaname> -- Creates (if necessary) the Arena, and opens it
            /dbm set <key> <value> -- Sets a value in the config file
            /dbm finish -- Leave from the Creation Session
            /dbm admin list <key> -- Gives you the actual list of stuff
            /dbm admin <enable/disable> <object> <name> -- Enables/Disables the specified object
            /dbm admin start -- Forcefully starts the Trial
            /dbm admin reload -- Reloads the config files, translations
            """;

    @Override
    public void execute(CommandSender sender) {
        sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_HELP)
                .replace("dbm", ChatColor.GREEN + "dbm" + ChatColor.YELLOW)
                .replace("admin", ChatColor.RED + "admin" + ChatColor.YELLOW)
                .replace("<", ChatColor.WHITE + "<" + ChatColor.GRAY)
                .replace(">", ChatColor.WHITE + ">" + ChatColor.YELLOW)
                .replace("--", ChatColor.WHITE + "--"));
    }
}
