package dev.gyongyosi.dbm.spigot.command.creator;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;

public class CommandSet implements Executable {

    private static final Map<String, String> CUSTOM_KEYS = Map.of("minsurvivors", "players.minimumSurvivors",
            "maxsurvivors", "players.maximumSurvivors");
    private final dev.gyongyosi.dbm.spigot.DbmPlugin plugin;
    private final Boolean isGlobal;
    private final String key;
    private final String value;

    public CommandSet(DbmPlugin plugin, String range, String key, String value) {
        this.plugin = plugin;
        if (range != null)
            this.isGlobal = range.equalsIgnoreCase("global");
        else
            this.isGlobal = null;
        if (isGlobal != null)
            this.key = key;
        else
            this.key = CUSTOM_KEYS.get(key);
        this.value = value;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        Optional<CreationSession> creationSession = plugin.getCreationSession(player.getUniqueId());
        if (creationSession.isEmpty()) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTCREATING));
        } else {
            if (Boolean.TRUE.equals(isGlobal)) {
                creationSession.get().setVariable(player, key, value);
            } else if (Boolean.FALSE.equals(isGlobal)) {
                creationSession.get().setObjectVariable(player, key, value);
            } else {
                creationSession.get().setSetting(key, value);
            }
        }
    }
}
