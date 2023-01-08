package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandLeave implements Executable {
    private final SpigotGame game;

    public CommandLeave(SpigotGame game){
        this.game = game;
    }

    @Override
    public void execute(CommandSender sender) {
        if (game != null) {
            Player p = (Player)sender;
            game.leaveGame(p);
        }
        else
            sender.sendMessage(LanguageHelper.getString("core.commands.notInGame"));

    }
}
