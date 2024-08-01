package dev.gyongyosi.dbm.spigot.command.factory;

import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.command.admin.CommandReload;
import dev.gyongyosi.dbm.spigot.command.admin.CommandStart;
import dev.gyongyosi.dbm.spigot.command.player.CommandHelp;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class AdminCommandFactory implements CommandFactory {
    @Override
    public Executable makeCommand(dev.gyongyosi.dbm.spigot.DbmPlugin plugin, String[] args, CommandSender commandSender) {
        // TODO
        if (args.length > 1) {
            switch (args[1].toLowerCase()) {
                case "reload" -> {
                    return new CommandReload(plugin);
                }
                case "start" -> {
                    return new CommandStart(plugin.getGame(((Player) commandSender).getUniqueId()).orElse(null));
                }
                    /*
                case "disable":
                    if (args.length == 4)
                        return new CommandAToggle(plugin, false, args[2].toLowerCase(), args[3].toLowerCase());
                    break;
                case "enable":
                    if (args.length == 4)
                        return new CommandAToggle(plugin, true, args[2].toLowerCase(), args[3].toLowerCase());
                    break;

                case "list":
                    if (args.length == 3)
                        return new CommandAList(plugin, args[2].toLowerCase());
                    break;*/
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

        if (args.length == 2) {
            Optional<SpigotGame> g = plugin.getGame(player.getUniqueId());
            if (g.isPresent()) {
                list.add("start");
            }
            list.add("reload");
            // TODO
            /*list.add("disable");
            list.add("enable");
            list.add("list");*/
        }
        /*else if (args.length == 3){
            if (args[1].equalsIgnoreCase("disable") || args[1].equalsIgnoreCase("enable")){
                list.add("gamecomponent");
                list.add("perk");
                list.add("item");
            }
            else if (args[1].equalsIgnoreCase("list")){
                list.add("gamecomponents");
                list.add("perks");
                list.add("items");
            }
        }
        else if (args.length == 4) {
            ArrayList<Component> componentList = plugin.getConfigurableList(args[2].toLowerCase());
            for (Component component : componentList) {
                if ((args[1].equalsIgnoreCase("disable") && component.isEnabled()) || (args[1].equalsIgnoreCase("enable") && !component.isEnabled()))
                    list.add(component.getFormattedName());
            }
        }*/
        return list;
    }
}