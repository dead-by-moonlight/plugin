package dev.gyongyosi.dbm.spigot.command.admin;

import dev.gyongyosi.dbm.api.game.GameStartTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandStart implements Executable {

    private final dev.gyongyosi.dbm.spigot.game.SpigotGame game;

    public CommandStart(SpigotGame game) {
        this.game = game;
    }


    @Override
    public void execute(CommandSender sender) {
        Player p = (Player) sender;
        if (!PermissionManager.hasAdminPermissions(p)) {
            p.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_PERMISSION));
            return;
        }
        if (game == null) {
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTINGAME));
            return;
        }
        game.start(GameStartTypeEnum.ADMIN);
    }
}
