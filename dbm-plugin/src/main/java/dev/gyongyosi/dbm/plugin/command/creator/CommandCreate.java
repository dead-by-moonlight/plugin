package dev.gyongyosi.dbm.plugin.command.creator;

import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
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
            Optional<CreationSession> playerSession = plugin.getCreatorSession(p.getUniqueId());
            if (playerSession.isPresent()) {
                p.sendMessage(LanguageManager.getLanguageFile(plugin).getString("core.commands.editing"));
                return;
            }
            Optional<CreationSession> arenaSession = plugin.getCreatorSession(name);
            if (!arenaSession.isPresent())
                AccessorCreatorCommands.getInstance().getSession(plugin, p, name);
            else
                AccessorCreatorCommands.getInstance().joinSession(arenaSession.get(), p);
        }
        else
            p.sendMessage(LanguageManager.getLanguageFile(plugin).getString("core.commands.permission"));
    }
}
