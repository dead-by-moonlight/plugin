package dev.gyongyosi.dbm.plugin.command.creator;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandDelete implements Executable {

    private final DbmPlugin plugin;
    private final String name;

    public CommandDelete(DbmPlugin plugin, String name) {
        this.plugin = plugin;
        this.name = name.toLowerCase();
    }

    @Override
    public void execute(CommandSender sender) {
        Player p = (Player) sender;
        if (PermissionManager.hasCreatorPermissions(p)) {
            Optional<CreationSession> playerSession = plugin.getCreationSession(p.getUniqueId());
            if (playerSession.isPresent()) {
                p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_EDITING));
                return;
            }
            Optional<CreationSession> arenaSession = plugin.getCreationSession(name);
            if (arenaSession.isPresent()) {
                p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_EDITING));
                return;
            }
            if (plugin.deleteArena(p, name))
                p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_DELETE_SUCCESS));
            else
                p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_DELETE_FAILURE));
        } else
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
    }
}