package dev.gyongyosi.dbm.plugin.command.test;

import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandAura implements Executable {
    private final DbmPlayer player;
    private final String see;
    private final boolean visibility;

    public CommandAura(DbmPlayer player, String see, boolean visibility) {
        this.player = player;
        this.see = see;
        this.visibility = visibility;
    }

    @Override
    public void execute(CommandSender sender) {
        if (see.equalsIgnoreCase("worldobjects")) {
            player.getGame().getArena().getWorldObjectList().stream()
                    .map(WorldObject::getAura)
                    .forEach(a -> a.setVisibility(new AuraReasonBuilder().withDbmPlayer(player).withVisibility(visibility).build()));
            return;
        }

        if (see.equalsIgnoreCase("hooks")) {
            player.getGame().getArena().getHookList().stream()
                    .map(Hook::getAura)
                    .forEach(a -> a.setVisibility(new AuraReasonBuilder().withDbmPlayer(player).withVisibility(visibility).build()));
            return;
        }


        Player player1 = Bukkit.getPlayer(see);
        if (player1 == null) {
            sender.sendMessage("Player is not found.");
            return;
        }

        DbmPlayer dbmPlayer = Cache.getPlayer(player1.getUniqueId()).orElse(null);
        if (dbmPlayer == null) {
            sender.sendMessage("Player is not in game.");
            return;
        }

        dbmPlayer.getAura().setVisibility(new AuraReasonBuilder().withDbmPlayer(player).withVisibility(visibility).build());
        sender.sendMessage("Aura was successfully added.");
    }
}
