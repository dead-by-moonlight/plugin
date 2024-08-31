package dev.gyongyosi.dbm.spigot.command.admin;

import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandStart implements Executable {

    private final SpigotTrial trial;

    public CommandStart(SpigotTrial trial) {
        this.trial = trial;
    }


    @Override
    public void execute(CommandSender sender) {
        Player p = (Player) sender;
        if (!PermissionManager.hasAdminPermissions(p)) {
            p.sendMessage(LanguageManager.getInstance().getString(dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum.COMMANDS_PERMISSION));
            return;
        }
        if (trial == null) {
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTINGAME));
            return;
        }
        trial.start(TrialStartTypeEnum.ADMIN);
    }
}
