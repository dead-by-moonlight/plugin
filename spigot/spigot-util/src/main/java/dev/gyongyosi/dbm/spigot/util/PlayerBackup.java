package dev.gyongyosi.dbm.spigot.util;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

public class PlayerBackup {
    public final UUID uuid;
    private final Location location;
    private final ItemStack[] itemStacks;
    private final GameMode gameMode;
    private final float xp;
    private final int level;
    private final double health;
    private final int foodLevel;
    private final float saturation;
    private final Collection<PotionEffect> activePotionEffects;
    private final Scoreboard scoreboard;
    private final float walkSpeed;

    public PlayerBackup(UUID uuid) {
        this.uuid = uuid;
        Player p = Bukkit.getPlayer(uuid);
        if (p == null) {
            throw new NullPointerException("Player is not online");
        }
        location = p.getLocation();
        itemStacks = p.getInventory().getContents();
        gameMode = p.getGameMode();
        xp = p.getExp();
        level = p.getLevel();
        health = (p.getHealth() > 20 ? 20 : p.getHealth());
        foodLevel = p.getFoodLevel();
        saturation = p.getSaturation();
        activePotionEffects = new ArrayList<>(p.getActivePotionEffects());
        scoreboard = p.getScoreboard();
        walkSpeed = p.getWalkSpeed();
    }

    public void restore() {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            player.teleport(location);
            player.getInventory().setContents(itemStacks);
            player.setGameMode(gameMode);
            player.setScoreboard(scoreboard);
            player.setWalkSpeed(walkSpeed);
            player.setExp(xp);
            player.setLevel(level);
            player.setHealth(health);
            player.setFoodLevel(foodLevel);
            player.setSaturation(saturation);
            for (PotionEffect effect : new ArrayList<>(player.getActivePotionEffects())) {
                player.removePotionEffect(effect.getType());
            }
            for (PotionEffect effect : activePotionEffects) {
                player.addPotionEffect(effect);
            }
        }

    }
}
