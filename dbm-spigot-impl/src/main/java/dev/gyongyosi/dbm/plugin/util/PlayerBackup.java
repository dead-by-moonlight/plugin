package dev.gyongyosi.dbm.plugin.util;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class PlayerBackup {
    public final UUID uuid;
    public final Location location;
    public final ItemStack[] itemStacks;
    public final GameMode gameMode;
    public final float xp;
    public final int level;
    public final double health;
    public final int foodLevel;
    public final float saturation;
    public PlayerBackup(UUID uuid){
        this.uuid = uuid;
        Player p = Bukkit.getPlayer(uuid);
        location = p.getLocation();
        itemStacks = p.getInventory().getContents();
        gameMode = p.getGameMode();
        xp = p.getExp();
        level = p.getLevel();
        health = (p.getHealth() > 20 ? 20 : p.getHealth());
        foodLevel = p.getFoodLevel();
        saturation = p.getSaturation();
    }

    public void restore(){
        Player player = Bukkit.getPlayer(uuid);
        player.teleport(location);
        player.getInventory().setContents(itemStacks);
        player.setGameMode(gameMode);
        player.setExp(xp);
        player.setLevel(level);
        player.setHealth(health);
        player.setFoodLevel(foodLevel);
        player.setSaturation(saturation);
    }
}
