package dev.gyongyosi.dbm.plugin.command.test;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandOpen implements Executable {

    private final DbmPlayer player;
    private final String object;

    public CommandOpen(DbmPlayer player, String object) {
        this.player = player;
        this.object = object;
    }

    @Override
    public void execute(CommandSender sender) {
        // TODO: Fix Endgame Collapse NPE or remove command altogether
        if (object.equalsIgnoreCase("gates")) {
            player.getGame().getArena().getExitGateList().stream()
                    .map(e -> (ExitGateImpl) e)
                    .filter(e -> !e.isPowered())
                    .forEach(e -> e.setPowered(true));
            player.getGame().getArena().getExitGateList()
                    .forEach(e -> e.setOpen(true));
        } else if (object.equalsIgnoreCase("hatch")) {
            player.getGame().getArena().getWorldObjectsOfType(Hatch.class).forEach(h -> h.getCore().setOpen(true));
        }
    }
}
