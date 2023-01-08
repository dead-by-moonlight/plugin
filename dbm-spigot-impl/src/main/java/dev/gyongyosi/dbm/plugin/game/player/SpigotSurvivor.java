package dev.gyongyosi.dbm.plugin.game.player;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.util.Message;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.game.player.AuraImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.timer.BukkitTimer;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Bukkit;

import java.util.Objects;
import java.util.UUID;

public class SpigotSurvivor extends SurvivorImpl {
    public SpigotSurvivor(DbmPlugin dbmPlugin, UUID uuid, Game game) {
        super(uuid, game, new AuraImpl(), new BukkitTimer(dbmPlugin, 40));
    }

    @Override
    public void sendMessage(Message... message) {
        Objects.requireNonNull(Bukkit.getPlayer(getId())).sendMessage(ConvertUtil.toString(message));
    }

    @Override
    public Position getLocation() {
        return ConvertUtil.toPosition(Objects.requireNonNull(Bukkit.getPlayer(getId())).getLocation());
    }

    // TODO
    @Override
    public boolean isHoldingItem() {
        return false;
    }
}
