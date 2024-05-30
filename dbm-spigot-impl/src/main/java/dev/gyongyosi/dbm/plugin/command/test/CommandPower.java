package dev.gyongyosi.dbm.plugin.command.test;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandPower implements Executable {
    private final DbmPlayer player;

    public CommandPower(DbmPlayer player) {
        this.player = player;
    }
    @Override
    public void execute(CommandSender sender) {
        player.getGame().getArena().getExitGateList().stream().map(e -> (ExitGateImpl)e).forEach(e -> e.setPowered(true));
    }
}
