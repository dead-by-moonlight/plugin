package dev.gyongyosi.dbm.spigot.command.creator;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandFinish implements Executable {

    private final dev.gyongyosi.dbm.spigot.DbmPlugin plugin;

    public CommandFinish(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        Optional<CreationSession> creationSession = plugin.getCreationSession(player.getUniqueId());
        if (creationSession.isEmpty()) {
            sender.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_NOTCREATING));
        } else {
            creationSession.get().leavePlayer(player.getUniqueId());
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LEFTCREATING));
        }
    }
}
