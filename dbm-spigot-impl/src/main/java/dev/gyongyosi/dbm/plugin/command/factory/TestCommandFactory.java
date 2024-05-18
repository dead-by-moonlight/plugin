package dev.gyongyosi.dbm.plugin.command.factory;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.command.player.CommandHelp;
import dev.gyongyosi.dbm.plugin.command.test.CommandAura;
import dev.gyongyosi.dbm.plugin.command.test.CommandClose;
import dev.gyongyosi.dbm.plugin.command.test.CommandOpen;
import dev.gyongyosi.dbm.plugin.command.test.CommandSkillCheck;
import dev.gyongyosi.dbm.plugin.util.CommandUsage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class TestCommandFactory implements CommandFactory {
    @Override
    public Executable makeCommand(DbmPlugin plugin, String[] args, CommandSender commandSender) {

        var opt = Cache.getPlayer(((Player) commandSender).getUniqueId());
        DbmPlayer player = opt.orElse(null);
        CommandUsage state =
                player == null ? CommandUsage.ON_SERVER :
                        (player.getGame().getInProgress() ? CommandUsage.IN_GAME : CommandUsage.IN_LOBBY);

        if (args.length > 1) {
            switch (args[1].toLowerCase()) {
                case "aura" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 3)
                        return new CommandAura(player, args[2], Boolean.parseBoolean(args[3]));
                }
                case "skillcheck" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 2)
                        return new CommandSkillCheck(Cache.getPlayer(Bukkit.getPlayer(args[2]).getUniqueId()).orElseThrow());
                }
                case "open" -> {
                    if (state == CommandUsage.IN_GAME)
                        return new CommandOpen(player);
                }
                case "close" -> {
                    if (state == CommandUsage.IN_GAME)
                        return new CommandClose(player);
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

        var opt = Cache.getPlayer(player.getUniqueId());
        DbmPlayer dbmPlayer = opt.orElse(null);
        CommandUsage state =
                dbmPlayer == null ? CommandUsage.ON_SERVER :
                        (dbmPlayer.getGame().getInProgress() ? CommandUsage.IN_GAME : CommandUsage.IN_LOBBY);

        if (args.length == 2) {
            if (state == CommandUsage.IN_GAME) {
                list.add("aura");
                list.add("skillcheck");
                list.add("close");
                list.add("open");
            }
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("aura")) {
                List<String> names = new ArrayList<>();
                names.add("worldobjects");
                names.add("hooks");
                dbmPlayer.getGame().getSurvivors().stream().map(DbmPlayer::getDisplayName).forEach(names::add);
                dbmPlayer.getGame().getKiller().ifPresent(k -> names.add(k.getDisplayName()));
                list.addAll(names);
            } else if (args[1].equalsIgnoreCase("skillcheck")) {
                List<String> names = new ArrayList<>();
                dbmPlayer.getGame().getSurvivors().forEach(s -> names.add(s.getDisplayName()));
                list.addAll(names);
            }
        } else if (args.length == 4) {
            if (args[1].equalsIgnoreCase("aura")) {
                list.add("true");
                list.add("false");
            }
        }
        return list;
    }

}
