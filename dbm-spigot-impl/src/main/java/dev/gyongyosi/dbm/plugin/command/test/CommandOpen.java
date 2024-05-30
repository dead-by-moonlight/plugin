package dev.gyongyosi.dbm.plugin.command.test;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandOpen implements Executable {

    private final DbmPlayer player;

    public CommandOpen(DbmPlayer player) {
        this.player = player;
    }

    @Override
    public void execute(CommandSender sender) {
        // TODO: Fix Endgame Collapse NPE or remove command altogether
        player.getGame().getArena().getExitGateList().stream()
                .map(e -> (ExitGateImpl)e)
                .filter(e -> !e.isPowered())
                .forEach(e -> e.setPowered(true));
        player.getGame().getArena().getExitGateList()
                .forEach(e -> e.setOpen(true));
    }
}
