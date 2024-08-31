package dev.gyongyosi.dbm.spigot.command.factory;

import dev.gyongyosi.dbm.spigot.ArenaLoader;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import dev.gyongyosi.dbm.spigot.command.player.CommandDbm;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlayerCommandFactory implements CommandFactory {
    @Override
    public Executable makeCommand(dev.gyongyosi.dbm.spigot.DbmPlugin plugin, String[] args, CommandSender commandSender) {
        if (args.length > 0) {
            switch (args[0].toLowerCase()) {
                case "help" -> {
                    return new dev.gyongyosi.dbm.spigot.command.player.CommandHelp();
                }
                case "play" -> {
                    return new dev.gyongyosi.dbm.spigot.command.player.CommandPlay(plugin);
                }
                case "list" -> {
                    if (args.length > 1)
                        return new dev.gyongyosi.dbm.spigot.command.player.CommandList(plugin, args[1].toLowerCase());
                }
                case "join" -> {
                    if (args.length > 1)
                        return new dev.gyongyosi.dbm.spigot.command.player.CommandJoin(plugin, plugin.getGame(((Player) commandSender).getUniqueId()).orElse(null), args[1].toLowerCase());
                }
                case "leave" -> {
                    var opt = plugin.getGame(((Player) commandSender).getUniqueId());
                    if (opt.isPresent())
                        return new dev.gyongyosi.dbm.spigot.command.player.CommandLeave(opt.get());
                }
                default -> {
                    return new dev.gyongyosi.dbm.spigot.command.player.CommandHelp();
                }
            }
        } else
            return new CommandDbm();
        return null;
    }

    @Override
    public List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 1) {
            Optional<SpigotTrial> g = plugin.getGame(player.getUniqueId());
            Optional<CreationSession> c = plugin.getCreationSession(player.getUniqueId());

            list.add("help");
            if (PermissionManager.hasPlayerPermissions(player)) {
                list.add("stats");
                list.add("list");
                if (c.isEmpty()) {
                    if (g.isEmpty()) {
                        list.add("join");
                        list.add("play");
                    } else {
                        list.add("leave");
                    }
                }
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("join")) {
                list.addAll(ArenaLoader.getArenaNames());
            } else if (args[0].equalsIgnoreCase("list")) {
                list.add("arenas");
                list.add("perks");
                list.add("items");
                list.add("worldobjects");
                list.add("statuseffects");
            } else if (args[0].equalsIgnoreCase("stats")) {
                list.add("player");
                list.add("arena");
            }
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("player")) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    list.add(p.getDisplayName());
                }
            } else if (args[1].equalsIgnoreCase("arena")) {
                list.addAll(ArenaLoader.getArenaNames());
            }
        }
        return list;
    }
}
