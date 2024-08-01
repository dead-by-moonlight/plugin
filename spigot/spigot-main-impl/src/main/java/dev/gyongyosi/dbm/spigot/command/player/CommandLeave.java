package dev.gyongyosi.dbm.spigot.command.player;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandLeave implements Executable {
    private final dev.gyongyosi.dbm.spigot.game.SpigotGame game;

    public CommandLeave(SpigotGame game) {
        this.game = game;
    }

    @Override
    public void execute(CommandSender sender) {
        if (game != null) {
            Player p = (Player) sender;
            game.leaveGame(p);
        } else
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_NOTINGAME));

    }
}
