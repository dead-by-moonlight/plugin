package dev.gyongyosi.dbm.spigot.command.factory;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.ComponentConfig;
import dev.gyongyosi.dbm.api.config.StatusEffectConfig;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.command.player.CommandHelp;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.command.test.CommandSkillCheck;
import dev.gyongyosi.dbm.spigot.command.CommandUsage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestCommandFactory implements CommandFactory {
    @Override
    public Executable makeCommand(dev.gyongyosi.dbm.spigot.DbmPlugin plugin, String[] args, CommandSender commandSender) {

        var opt = Cache.getPlayer(((Player) commandSender).getUniqueId());
        DbmPlayer player = opt.orElse(null);
        CommandUsage state =
                player == null ? CommandUsage.ON_SERVER :
                        (player.getGame().getInProgress() ? CommandUsage.IN_GAME : CommandUsage.IN_LOBBY);

        if (args.length > 1) {
            switch (args[1].toLowerCase()) {
                case "aura" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 3)
                        return new dev.gyongyosi.dbm.spigot.command.test.CommandAura(player, args[2], Boolean.parseBoolean(args[3]));
                }
                case "skillcheck" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 2)
                        return new CommandSkillCheck(Cache.getPlayer(Bukkit.getPlayer(args[2]).getUniqueId()).orElseThrow());
                }
                case "open" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 2)
                        return new dev.gyongyosi.dbm.spigot.command.test.CommandOpen(player, args[2]);
                }
                case "close" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 2)
                        return new dev.gyongyosi.dbm.spigot.command.test.CommandClose(player, args[2]);
                }
                case "damage" -> {
                    if (state == CommandUsage.IN_GAME)
                        return new dev.gyongyosi.dbm.spigot.command.test.CommandDamage(player);
                }
                case "give" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 3)
                        return new dev.gyongyosi.dbm.spigot.command.test.CommandGive(player, args[2], args[3]);
                }
                case "power" -> {
                    if (state == CommandUsage.IN_GAME)
                        return new dev.gyongyosi.dbm.spigot.command.test.CommandPower(player);
                }
                case "statuseffect" -> {
                    if (state == CommandUsage.IN_GAME && args.length > 3) {
                        if (args.length > 4)
                            return new dev.gyongyosi.dbm.spigot.command.test.CommandStatusEffect(player, args[2], Boolean.parseBoolean(args[3]), Long.parseLong(args[4]));
                        else if (args[3].equalsIgnoreCase("false"))
                            return new dev.gyongyosi.dbm.spigot.command.test.CommandStatusEffect(player, args[2], Boolean.parseBoolean(args[3]), 0);
                    }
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
        DbmPlayer dbmPlayer = opt.orElseThrow();
        CommandUsage state = getUsage(dbmPlayer);

        if (args.length == 2) {
            if (state == CommandUsage.IN_GAME) {
                list.add("aura");
                list.add("skillcheck");
                list.add("close");
                list.add("open");
                list.add("damage");
                list.add("give");
                list.add("power");
                list.add("statuseffect");
            }
        } else if (args.length == 3) {
            if (args[1].equalsIgnoreCase("aura")) {
                List<String> names = new ArrayList<>();
                names.add("worldobjects");
                names.add("hooks");
                dbmPlayer.getGame().getSurvivors().stream()
                        .map(DbmPlayer::getDisplayName)
                        .forEach(names::add);
                dbmPlayer.getGame().getKiller().ifPresent(k -> names.add(k.getDisplayName()));
                list.addAll(names);
            } else if (args[1].equalsIgnoreCase("skillcheck")) {
                dbmPlayer.getGame().getSurvivors().stream()
                        .map(Survivor::getDisplayName)
                        .forEach(list::add);
            } else if (args[1].equalsIgnoreCase("give")) {
                DeadByMoonlightApi.getApiInstance().getComponentsOfType(ItemCore.class).stream().map(Class::getSimpleName).forEach(list::add);
            } else if (args[1].equalsIgnoreCase("open") || args[1].equalsIgnoreCase("close")) {
                list.add("gates");
                list.add("hatch");
            } else if (args[1].equalsIgnoreCase("statuseffect")) {
                DeadByMoonlightApi.getApiInstance().getConfigsOfType(StatusEffectConfig.class).stream()
                        .map(ComponentConfig::getConfigName)
                        .forEach(list::add);
            }
        } else if (args.length == 4) {
            if (args[1].equalsIgnoreCase("aura")) {
                list.add("true");
                list.add("false");
            } else if (args[1].equalsIgnoreCase("give")) {
                Arrays.stream(RarityEnum.values())
                        .map(RarityEnum::toString)
                        .forEach(list::add);
            } else if (args[1].equalsIgnoreCase("skillcheck")) {
                list.add("true");
                list.add("false");
            }
        }
        return list;
    }

    private CommandUsage getUsage(DbmPlayer dbmPlayer) {
        if (dbmPlayer == null)
            return CommandUsage.ON_SERVER;
        if (dbmPlayer.getGame().getInProgress())
            return CommandUsage.IN_GAME;
        else
            return CommandUsage.IN_LOBBY;
    }

}
