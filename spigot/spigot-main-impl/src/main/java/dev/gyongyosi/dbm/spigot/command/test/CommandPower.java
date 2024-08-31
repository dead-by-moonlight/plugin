package dev.gyongyosi.dbm.spigot.command.test;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.spigot.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandPower implements Executable {
    private final DbmPlayer player;

    public CommandPower(DbmPlayer player) {
        this.player = player;
    }

    @Override
    public void execute(CommandSender sender) {
        player.getTrial().getArena().getExitGateList().stream().map(e -> (ExitGateImpl) e).forEach(e -> e.setPowered(true));
    }
}
