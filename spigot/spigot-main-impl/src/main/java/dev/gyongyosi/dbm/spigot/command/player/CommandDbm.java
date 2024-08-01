package dev.gyongyosi.dbm.spigot.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class CommandDbm implements Executable {
    @Override
    public void execute(CommandSender sender) {
        sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_DBM) + ChatColor.AQUA + " Made by: Kikikan");
    }
}
