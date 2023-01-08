package dev.gyongyosi.dbm.plugin.command.factory;

import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.command.creator.CommandCreate;
import dev.gyongyosi.dbm.plugin.command.creator.CommandFinish;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CreatorCommandFactory implements CommandFactory{
    @Override
    public Executable makeCommand(DbmPlugin plugin, String[] args, CommandSender commandSender) {
        if (args.length > 1) {
            switch (args[1].toLowerCase()) {
                case "create":
                case "edit":
                    if (args.length > 2)
                        return new CommandCreate(plugin, args[2]);
                    break;
                case "set":
                    // TODO
                    /*if (args.length > 3) {
                        return new CommandSetAmount(plugin, args[2].toLowerCase(), args[3]);

                    }*/
                    break;
                case "finish":
                    return new CommandFinish(plugin);
            }
        }
        return null;
    }

    @Override
    public List<String> suggestCommands(DbmPlugin plugin, Player player, String[] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 2) {
            Optional<CreationSession> c = plugin.getCreationSession(player.getUniqueId());
            if (c.isPresent()){
                list.add("set");
                list.add("finish");
            }
            else {
                list.add("create");
                list.add("edit");
            }
        }
        else if (args.length == 3){
            if (args[1].equalsIgnoreCase("edit")){
                list.addAll(ArenaLoader.getArenaNames());
            }
            else if (args[1].equalsIgnoreCase("set")){
                list.add("minsurvivors");
                list.add("gentospawn");
                list.add("gentorepair");
                list.add("genrepairtime");
                list.add("genhorizontaldistance");
                list.add("genverticaldistance");
                list.add("chesttospawn");
            }
        }
        return list;
    }
}
