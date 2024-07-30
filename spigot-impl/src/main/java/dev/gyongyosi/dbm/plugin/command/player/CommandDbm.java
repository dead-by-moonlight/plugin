package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class CommandDbm implements Executable {
    @Override
    public void execute(CommandSender sender) {
        sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_DBM) + ChatColor.AQUA + " Made by: Kikikan");
    }
}
