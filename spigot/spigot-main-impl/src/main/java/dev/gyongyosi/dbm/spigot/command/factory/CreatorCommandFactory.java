package dev.gyongyosi.dbm.spigot.command.factory;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.spigot.ArenaLoader;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.command.creator.CommandCreate;
import dev.gyongyosi.dbm.spigot.command.creator.CommandDelete;
import dev.gyongyosi.dbm.spigot.command.creator.CommandFinish;
import dev.gyongyosi.dbm.spigot.command.creator.CommandSet;
import dev.gyongyosi.dbm.spigot.command.player.CommandHelp;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CreatorCommandFactory implements CommandFactory {
    @Override
    public Executable makeCommand(dev.gyongyosi.dbm.spigot.DbmPlugin plugin, String[] args, CommandSender commandSender) {
        if (args.length > 1) {
            switch (args[1].toLowerCase()) {
                case "create", "edit" -> {
                    if (args.length > 2)
                        return new CommandCreate(plugin, args[2]);
                }
                case "set" -> {
                    if (args.length > 4) {
                        return new CommandSet(plugin, args[2].toLowerCase(), args[3], args[4]);
                    } else if (args.length == 4) {
                        return new CommandSet(plugin, null, args[2], args[3]);
                    }
                }
                case "finish" -> {
                    return new CommandFinish(plugin);
                }
                case "delete" -> {
                    if (args.length > 2)
                        return new CommandDelete(plugin, args[2]);
                }
                default -> {
                    return new CommandHelp();
                }
            }
        }
        return null;
    }

    @Override
    public List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args) {
        List<String> list = new ArrayList<>();
        Optional<CreationSession> c = plugin.getCreationSession(player.getUniqueId());
        if (args.length == 2) {
            if (c.isPresent()) {
                list.add("set");
                list.add("finish");
            } else {
                list.add("create");
                list.add("edit");
                list.add("delete");
            }
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("edit")) {
                list.addAll(ArenaLoader.getArenaNames());
                ArenaLoader.getArenaErrorEntries().stream()
                        .map(Map.Entry::getKey).forEach(list::add);
            } else if (args[1].equalsIgnoreCase("delete")) {
                ArenaLoader.getArenaNames().stream()
                        .filter(name -> plugin.getCreationSession(name).isEmpty())
                        .forEach(list::add);
                ArenaLoader.getArenaErrorEntries().stream()
                        .map(Map.Entry::getKey)
                        .forEach(list::add);
            } else if (args[1].equalsIgnoreCase("set")) {
                if (c.isEmpty())
                    return list;

                list.add("global");
                list.add("object");
                list.add("minsurvivors");
                list.add("maxsurvivors");
            }
        } else if (args.length == 4) {
            if (c.isEmpty())
                return list;

            if (args[2].equalsIgnoreCase("object")) {
                list.addAll(c.get().getSelectedKeys(player.getUniqueId()));
            } else if (args[2].equalsIgnoreCase("global")) {
                list.addAll(getGlobalWorldObjectConfigKeys());
            }
        }
        return list;
    }

    private List<String> getGlobalWorldObjectConfigKeys() {
        List<String> list = new ArrayList<>();
        DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class).stream()
                .map(WorldObjectConfig::getDefaultArenaGlobalConfig)
                .map(Map::keySet)
                .forEach(list::addAll);
        return list;
    }
}
