package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class CommandJoin implements Executable {

    private final DbmPlugin dbmPlugin;
    private final Game game;
    private final String arenaName;

    public CommandJoin(DbmPlugin dbmPlugin, Game game, String arenaName) {
        this.dbmPlugin = dbmPlugin;
        this.game = game;
        this.arenaName = arenaName;
    }

    @Override
    public void execute(CommandSender sender) {
        Player p = (Player) sender;
        if (!PermissionManager.hasPlayerPermissions(p)) {
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
            return;
        }
        if (game != null) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTINGAME));
            return;
        }
        if (!ArenaLoader.isArenaLoaded(arenaName)) {
            Optional<CreationSession> optionalCreationSession = dbmPlugin.getCreationSession(arenaName);
            if (optionalCreationSession.isPresent()) {
                sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_EDITING));
                return;
            }
            String error = ArenaLoader.getErrorMessage(arenaName);
            if (error != null) {
                sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_ERROR) + "\n" + ChatColor.RED + error);
                return;
            }
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_NOTFOUND));
        } else {
            Optional<SpigotGame> optionalGame = dbmPlugin.getGame(arenaName);
            optionalGame.ifPresent(spigotGame -> spigotGame.joinGame(p));
        }
    }
}
