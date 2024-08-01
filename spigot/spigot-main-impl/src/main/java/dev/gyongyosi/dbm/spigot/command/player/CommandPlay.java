package dev.gyongyosi.dbm.spigot.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CommandPlay implements Executable {

    private final dev.gyongyosi.dbm.spigot.DbmPlugin dbmPlugin;

    public CommandPlay(DbmPlugin dbmPlugin) {
        this.dbmPlugin = dbmPlugin;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        if (!PermissionManager.hasPlayerPermissions(player)) {
            player.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_PERMISSION));
            return;
        }
        if (dbmPlugin.getGame(player.getUniqueId()).isPresent()) {
            player.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_INGAME));
            return;
        }
        List<dev.gyongyosi.dbm.spigot.game.SpigotGame> games = dbmPlugin.getGameList();
        List<dev.gyongyosi.dbm.spigot.game.SpigotGame> suitable = new ArrayList<>();
        for (dev.gyongyosi.dbm.spigot.game.SpigotGame g : games) {
            if (!g.getInProgress() && !g.isFull()) {
                suitable.add(g);
            }
        }
        if (suitable.isEmpty()) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_NOAVAILABLE));
            return;
        }
        SpigotGame game = suitable.get(0);
        for (int i = 1; i < suitable.size(); i++) {
            if (suitable.get(i).getPlayerCount() > game.getPlayerCount())
                game = suitable.get(i);
        }
        game.joinGame(player);
    }
}
