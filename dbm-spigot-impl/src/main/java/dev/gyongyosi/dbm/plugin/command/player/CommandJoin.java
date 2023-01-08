package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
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
        if (PermissionManager.hasPlayerPermissions(p)) {
            if (game == null) {
                Optional<Arena> optionalArena = dbmPlugin.getArena(arenaName);
                if (optionalArena.isPresent()) {
                    if (optionalArena.get().isUsable()) {
                        Optional<SpigotGame> optionalGame = dbmPlugin.getGame(optionalArena.get());
                        if (optionalGame.isEmpty()) {
                            p.sendMessage("Error, game not found.");
                            dbmPlugin.getLogger().severe("Game for Arena not found: " + optionalArena.get().getName());
                            return;
                        }
                        optionalGame.get().joinGame(p);
                    } else
                        sender.sendMessage(LanguageHelper.getString("core.commands.arenaUnderConstruction"));
                } else {
                    Optional<Arena> world = ArenaLoader.getArena(arenaName);
                    if (world.isEmpty())
                        sender.sendMessage(LanguageHelper.getString("core.commands.arenaNotFound"));
                    else {
                        sender.sendMessage(LanguageHelper.getString("core.commands.arenaError")+ "\n" + ChatColor.RED + world.get().errorMessage());
                    }
                }
            } else
                sender.sendMessage(LanguageHelper.getString("core.commands.inGame"));
        }
        else
            p.sendMessage(LanguageHelper.getString("core.commands.permission"));
    }
}
