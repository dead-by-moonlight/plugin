package dev.gyongyosi.dbm.spigot.command.creator;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandDelete implements Executable {

    private final dev.gyongyosi.dbm.spigot.DbmPlugin plugin;
    private final String name;

    public CommandDelete(DbmPlugin plugin, String name) {
        this.plugin = plugin;
        this.name = name.toLowerCase();
    }

    @Override
    public void execute(CommandSender sender) {
        Player p = (Player) sender;
        if (PermissionManager.hasCreatorPermissions(p)) {
            Optional<dev.gyongyosi.dbm.spigot.CreationSession> playerSession = plugin.getCreationSession(p.getUniqueId());
            if (playerSession.isPresent()) {
                p.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_EDITING));
                return;
            }
            Optional<CreationSession> arenaSession = plugin.getCreationSession(name);
            if (arenaSession.isPresent()) {
                p.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_ARENA_EDITING));
                return;
            }
            if (plugin.deleteArena(p, name))
                p.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_ARENA_DELETE_SUCCESS));
            else
                p.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_ARENA_DELETE_FAILURE));
        } else
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
    }
}