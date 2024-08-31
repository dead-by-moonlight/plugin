package dev.gyongyosi.dbm.spigot.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandLeave implements Executable {
    private final SpigotTrial trial;

    public CommandLeave(SpigotTrial trial) {
        this.trial = trial;
    }

    @Override
    public void execute(CommandSender sender) {
        if (trial != null) {
            Player p = (Player) sender;
            trial.leaveGame(p);
        } else
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTINGAME));

    }
}
