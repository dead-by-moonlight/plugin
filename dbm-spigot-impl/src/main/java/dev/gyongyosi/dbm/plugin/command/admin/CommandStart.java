package dev.gyongyosi.dbm.plugin.command.admin;

import dev.gyongyosi.dbm.main.util.GameStartTypeEnum;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandStart implements Executable {

    private final SpigotGame game;

    public CommandStart(SpigotGame game) {
        this.game = game;
    }


    @Override
    public void execute(CommandSender sender) {
        Player p = (Player)sender;
        if (!PermissionManager.hasAdminPermissions(p)) {
            p.sendMessage(LanguageHelper.getString("core.commands.permission"));
            return;
        }
        if (game == null) {
            p.sendMessage(LanguageHelper.getString("core.commands.notInGame"));
            return;
        }
        game.start(GameStartTypeEnum.ADMIN);
    }
}
