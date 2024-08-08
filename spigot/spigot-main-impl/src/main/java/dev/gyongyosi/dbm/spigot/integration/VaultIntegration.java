package dev.gyongyosi.dbm.spigot.integration;

import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.SettingsLoader;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import org.bukkit.Bukkit;

public class VaultIntegration {

    private VaultIntegration() {

    }

    public static void addBalance(DbmPlugin plugin, SpigotGame game) {
        if (SettingsLoader.isVaultIntegration()) {
            game.getSpigotSurvivors().forEach(p -> VaultIntegration.addBalance(plugin, p));
            game.getSpigotKiller().ifPresent(p -> VaultIntegration.addBalance(plugin, p));
        }
    }

    private static void addBalance(DbmPlugin plugin, DbmPlayerImpl player) {
        var sum = player.getPoints().stream().reduce(0D, Double::sum);
        plugin.getEconomy().depositPlayer(Bukkit.getPlayer(player.getId()), sum * SettingsLoader.getVaultExchangeRate());

    }
}
