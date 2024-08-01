package dev.gyongyosi.dbm.spigot.command.test;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.StatusEffectConfig;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.spigot.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandStatusEffect implements Executable {

    private final DbmPlayer player;
    private final boolean active;
    private final long time;
    private final Class<? extends StatusEffectCore> coreClass;

    public CommandStatusEffect(DbmPlayer player, String statusEffect, boolean active, long time) {
        this.player = player;
        this.active = active;
        this.time = time;
        var config = DeadByMoonlightApi.getApiInstance().getConfigsOfType(StatusEffectConfig.class).stream()
                .filter(c -> c.getConfigName().equalsIgnoreCase(statusEffect))
                .findFirst().orElseThrow();
        try {
            this.coreClass = (Class<? extends StatusEffectCore>) Class.forName(config.getClassPath());
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public void execute(CommandSender sender) {
        if (active)
            player.getStatusEffectOfType(coreClass).orElseThrow().on(time);
        else
            player.getStatusEffectOfType(coreClass).orElseThrow().off();
    }
}
