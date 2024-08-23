package dev.gyongyosi.dbm.spigot.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class CommandHelp implements Executable {
    public static final String HELP_TEXT = """
            §aHere are the available commands:
            /dbm -- The base command
            /dbm help -- This menu
            /dbm list <arenas/perks/items/gamecomponents/worldobjects/statuseffects> -- Gives you a list of the specified objects
            /dbm play -- Joins the Arena with the most Players that is not full
            /dbm join <arenaname> -- Joins the specified Arena
            /dbm leave -- Leave from the Arena/Game
            /dbm creator [create/edit] <arenaname> -- Creates (if necessary) the Arena, and opens it
            /dbm creator delete <arenaname> -- Deletes the specified Arena (it does not actually delete the file, just renames it)
            /dbm creator set <key> <value> -- Sets a value in the config file
            /dbm creator finish -- Leave from the Creation Session
            /dbm admin start -- Forcefully starts the currently joined Trial
            """;

    @Override
    public void execute(CommandSender sender) {
        sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_HELP)
                .replace("dbm", ChatColor.GREEN + "dbm" + ChatColor.YELLOW)
                .replace("creator", ChatColor.AQUA + "creator" + ChatColor.YELLOW)
                .replace("admin", ChatColor.RED + "admin" + ChatColor.YELLOW)
                .replace("[", ChatColor.WHITE + "[" + ChatColor.YELLOW)
                .replace("]", ChatColor.WHITE + "]" + ChatColor.YELLOW)
                .replace("<", ChatColor.WHITE + "<" + ChatColor.GRAY)
                .replace(">", ChatColor.WHITE + ">" + ChatColor.YELLOW)
                .replace("--", ChatColor.WHITE + "--"));
    }
}
