package dev.gyongyosi.dbm.plugin.command.creator;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandFinish implements Executable {

    private final DbmPlugin plugin;

    public CommandFinish(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        Optional<CreationSession> creationSession = plugin.getCreationSession(player.getUniqueId());
        if (creationSession.isEmpty()) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTCREATING));
        } else {
            creationSession.get().leavePlayer(player.getUniqueId());
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LEFTCREATING));
        }
    }
}
