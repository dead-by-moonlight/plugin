package dev.gyongyosi.dbm.plugin.command.factory;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdminCommandFactory implements CommandFactory{
    @Override
    public Executable makeCommand(DbmPlugin plugin, String[] args, CommandSender commandSender) {
        if (s.length > 1) {
            switch (s[1].toLowerCase()) {
                case "start":
                    return new CommandAStart(plugin, plugin.getGame((Player) commandSender));
                case "disable":
                    if (s.length == 4)
                        return new CommandAToggle(plugin, false, s[2].toLowerCase(), s[3].toLowerCase());
                    break;
                case "enable":
                    if (s.length == 4)
                        return new CommandAToggle(plugin, true, s[2].toLowerCase(), s[3].toLowerCase());
                    break;
                case "reload":
                    return new CommandAReload(plugin);
                case "list":
                    if (s.length == 3)
                        return new CommandAList(plugin, s[2].toLowerCase());
                    break;
            }
        }
        return null;
    }

    @Override
    public List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 2){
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
            ArrayList<Configurable> configurableList = plugin.getConfigurableList(args[2].toLowerCase());
            for (Configurable configurable : configurableList) {
                if ((args[1].equalsIgnoreCase("disable") && configurable.isEnabled()) || (args[1].equalsIgnoreCase("enable") && !configurable.isEnabled()))
                    list.add(configurable.getFormattedName());
            }
        }
        return list;
    }
}
