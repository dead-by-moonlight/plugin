package dev.gyongyosi.dbm.plugin.command.factory;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public interface CommandFactory {
    Executable makeCommand(DbmPlugin plugin, String[] args, CommandSender commandSender);

    List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args);

}
