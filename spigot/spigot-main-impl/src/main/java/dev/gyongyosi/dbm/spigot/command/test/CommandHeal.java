package dev.gyongyosi.dbm.spigot.command.test;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.spigot.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandHeal implements Executable {
    private final DbmPlayer dbmPlayer;

    public CommandHeal(DbmPlayer dbmPlayer) {
        this.dbmPlayer = dbmPlayer;
    }

    @Override
    public void execute(CommandSender sender) {
        if (dbmPlayer instanceof Survivor s) {
            s.getHealth().setHealProgress(s.getHealth().getMaxHealProgress());
        }
    }
}
