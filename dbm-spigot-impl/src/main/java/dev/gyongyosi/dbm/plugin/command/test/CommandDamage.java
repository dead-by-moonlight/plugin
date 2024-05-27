package dev.gyongyosi.dbm.plugin.command.test;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandDamage implements Executable {

    private final DbmPlayer player;

    public CommandDamage(DbmPlayer player) {
        this.player = player;
    }

    @Override
    public void execute(CommandSender sender) {
        if (player instanceof Survivor survivor) {
            survivor.damage();
        }
    }
}
