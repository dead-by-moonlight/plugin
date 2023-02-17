package dev.gyongyosi.dbm.plugin.command.creator;

import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandSet implements Executable {

    private final DbmPlugin plugin;
    private final boolean isGlobal;
    private final String key;
    private final String value;

    public CommandSet(DbmPlugin plugin, String range, String key, String value) {
        this.plugin = plugin;
        this.isGlobal = range.equalsIgnoreCase("global");
        this.key = key;
        this.value = value;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        Optional<CreationSession> creationSession = plugin.getCreationSession(player.getUniqueId());
        if (creationSession.isEmpty()){
            sender.sendMessage(LanguageHelper.getString("core.commands.notCreating"));
        }
        else {
            if (isGlobal) {
                creationSession.get().setVariable(player, key, value);
            } else {
                creationSession.get().setObjectVariable(player, key, value);
            }
        }
    }
}
