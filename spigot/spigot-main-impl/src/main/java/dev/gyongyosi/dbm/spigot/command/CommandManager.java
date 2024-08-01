package dev.gyongyosi.dbm.spigot.command;

import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.command.factory.PlayerCommandFactory;
import dev.gyongyosi.dbm.spigot.command.player.CommandHelp;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final dev.gyongyosi.dbm.spigot.DbmPlugin plugin;
    private final Map<String, dev.gyongyosi.dbm.spigot.command.factory.CommandFactory> factoryMap = new HashMap<>();

    public CommandManager(DbmPlugin plugin) {
        this.plugin = plugin;
        factoryMap.put("admin", new dev.gyongyosi.dbm.spigot.command.factory.AdminCommandFactory());
        factoryMap.put("creator", new dev.gyongyosi.dbm.spigot.command.factory.CreatorCommandFactory());
        if (ClassManager.isClassLoaded("dev.gyongyosi.dbm.spigot.command.factory.TestCommandFactory")) {
            factoryMap.put("test", new dev.gyongyosi.dbm.spigot.command.factory.TestCommandFactory());
            plugin.getLogger().info("Debug commands are enabled!");
        }

    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only online players can use this plugin's commands.");
            return true;
        }
        dev.gyongyosi.dbm.spigot.command.factory.CommandFactory factory = getCommandFactory(command, args);
        Executable cmd;
        cmd = factory.makeCommand(plugin, args, sender);
        if (cmd == null)
            cmd = new CommandHelp();
        cmd.execute(sender);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player p) {
            dev.gyongyosi.dbm.spigot.command.factory.CommandFactory factory = getCommandFactory(command, args);
            List<String> list = factory.suggestCommands(plugin, p, args);
            if (args.length == 1) {
                List<String> permissions = PermissionManager.getPermissions(p);
                permissions.remove("player"); // Player commands don't have a permission prefix.
                list.addAll(permissions);
            }
            ArrayList<String> list2 = new ArrayList<>(list);
            for (String st : list2) {
                if (!st.toLowerCase().startsWith(args[args.length - 1].toLowerCase())) {
                    list.remove(st);
                }
            }
            Collections.sort(list);
            return list;
        }
        return new ArrayList<>();
    }

    private dev.gyongyosi.dbm.spigot.command.factory.CommandFactory getCommandFactory(Command c, String[] s) {
        if (c.getName().equalsIgnoreCase("dbm") && s.length > 0 && factoryMap.containsKey(s[0])) {
            return factoryMap.get(s[0]);
        }
        return new PlayerCommandFactory();
    }


}
