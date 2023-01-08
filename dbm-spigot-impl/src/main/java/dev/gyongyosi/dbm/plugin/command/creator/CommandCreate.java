package dev.gyongyosi.dbm.plugin.command.creator;

import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandCreate implements Executable {

    private final DbmPlugin plugin;
    private final String name;

    public CommandCreate(DbmPlugin plugin, String name){
        this.plugin = plugin;
        this.name = name.toLowerCase();
    }

    @Override
    public void execute(CommandSender sender) {
        Player p = (Player)sender;
        if (PermissionManager.hasCreatorPermissions(p)) {
            Optional<CreationSession> playerSession = plugin.getCreationSession(p.getUniqueId());
            if (playerSession.isPresent()) {
                p.sendMessage(LanguageHelper.getString("core.commands.editing"));
                return;
            }
            plugin.joinCreationSession(p, name);
        }
        else
            p.sendMessage(LanguageHelper.getString("core.commands.permission"));
    }
}
