package dev.gyongyosi.dbm.plugin.command.creator;

import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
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
            if (!ArenaLoader.getArenaNames().contains(name)) {
                p.sendMessage(LanguageHelper.getString("core.commands.arenaNotFound"));
                return;
            }
            Optional<CreationSession> playerSession = plugin.getCreationSession(p.getUniqueId());
            if (playerSession.isPresent()) {
                p.sendMessage(LanguageHelper.getString("core.commands.editing"));
                return;
            }
            Optional<CreationSession> arenaSession = plugin.getCreationSession(name);
            if (arenaSession.isPresent()) {
                p.sendMessage(LanguageHelper.getString("core.commands.arenaUnderConstruction"));
                return;
            }
            if (plugin.deleteArena(p, name))
                p.sendMessage(LanguageHelper.getString("core.commands.arenaDelete.success"));
            else
                p.sendMessage(LanguageHelper.getString("core.commands.arenaDelete.failure"));
        } else
            p.sendMessage(LanguageHelper.getString("core.commands.permission"));
    }
}