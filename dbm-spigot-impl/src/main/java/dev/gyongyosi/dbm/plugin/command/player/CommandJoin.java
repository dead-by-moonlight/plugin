package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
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
        Player p = (Player)sender;
        if (!PermissionManager.hasPlayerPermissions(p)) {
            p.sendMessage(LanguageHelper.getString("core.commands.permission"));
            return;
        }
        if (game != null) {
            sender.sendMessage(LanguageHelper.getString("core.commands.inGame"));
            return;
        }
        if (!ArenaLoader.isArenaLoaded(arenaName)) {
            Optional<CreationSession> optionalCreationSession = dbmPlugin.getCreationSession(arenaName);
            if (optionalCreationSession.isPresent()) {
                sender.sendMessage(LanguageHelper.getString("core.commands.arenaUnderConstruction"));
                return;
            }
            String error = ArenaLoader.getErrorMessage(arenaName);
            if (error != null) {
                sender.sendMessage(LanguageHelper.getString("core.commands.arenaError")+ "\n" + ChatColor.RED + error);
                return;
            }
            sender.sendMessage(LanguageHelper.getString("core.commands.arenaNotFound"));
        } else {
            Optional<SpigotGame> optionalGame = dbmPlugin.getGame(arenaName);
            optionalGame.ifPresent(spigotGame -> spigotGame.joinGame(p));
        }
    }
}
