package dev.gyongyosi.dbm.spigot.command.factory;

import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public interface CommandFactory {
    Executable makeCommand(dev.gyongyosi.dbm.spigot.DbmPlugin plugin, String[] args, CommandSender commandSender);

    List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args);

}
