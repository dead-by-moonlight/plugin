package dev.gyongyosi.dbm.spigot.command.test;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.spigot.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandDamage implements Executable {

    private final DbmPlayer player;

    public CommandDamage(DbmPlayer player) {
        this.player = player;
    }

    @Override
    public void execute(CommandSender sender) {
        if (player instanceof Survivor survivor) {
            if (survivor.getHealth().getState() == HealthStateEnum.INJURED) {
                survivor.getHealth().setDeepWound(true);
            } else {
                survivor.damage();
            }
        }
    }
}
