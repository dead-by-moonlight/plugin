package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CommandPlay implements Executable {

    private final DbmPlugin dbmPlugin;

    public CommandPlay(DbmPlugin dbmPlugin) {
        this.dbmPlugin = dbmPlugin;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        if (!PermissionManager.hasPlayerPermissions(player)) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
            return;
        }
        if (dbmPlugin.getGame(player.getUniqueId()).isPresent()) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_INGAME));
            return;
        }
        List<SpigotGame> games = dbmPlugin.getGameList();
        List<SpigotGame> suitable = new ArrayList<>();
        for (SpigotGame g : games) {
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
