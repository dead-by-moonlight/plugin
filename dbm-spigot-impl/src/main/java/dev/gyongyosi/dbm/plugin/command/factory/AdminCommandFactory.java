package dev.gyongyosi.dbm.plugin.command.factory;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;


public class AdminCommandFactory implements CommandFactory{
    @Override
    public Executable makeCommand(DbmPlugin plugin, String[] args, CommandSender commandSender) {
        // TODO
        /*if (args.length > 1) {
            switch (args[1].toLowerCase()) {
                case "start":
                    return new CommandAStart(plugin, plugin.getGame((Player) commandSender));
                case "disable":
                    if (args.length == 4)
                        return new CommandAToggle(plugin, false, args[2].toLowerCase(), args[3].toLowerCase());
                    break;
                case "enable":
                    if (args.length == 4)
                        return new CommandAToggle(plugin, true, args[2].toLowerCase(), args[3].toLowerCase());
                    break;
                case "reload":
                    return new CommandReload(plugin);
                case "list":
                    if (args.length == 3)
                        return new CommandAList(plugin, args[2].toLowerCase());
                    break;
            }
        }*/
        return null;
    }

    @Override
    public List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args) {
        List<String> list = new ArrayList<>();
        // TODO
        /*if (args.length == 2){
            Optional<Game> g = plugin.getGame(player);
            if (g.isPresent()){
                list.add("start");
            }
            list.add("reload");
            list.add("disable");
            list.add("enable");
            list.add("list");
        }
        else if (args.length == 3){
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