package dev.gyongyosi.dbm.spigot;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class SettingsLoader {

    private static boolean isParallelLoad = true;
    private static boolean isVaultIntegration = false;
    private static double vaultExchangeRate = 50;

    public static void loadSettings(DbmPlugin plugin) {
        new File(plugin.getDataFolder(), "config").mkdirs();
        File file = new File(plugin.getDataFolder() + "/config/settings.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        YamlConfiguration settings = YamlConfiguration.loadConfiguration(file);
        isParallelLoad = settings.getBoolean("parallel.load", true);
        settings.set("parallel.load", isParallelLoad);

        isVaultIntegration = settings.getBoolean("vault-integration.enabled", false);
        settings.set("vault-integration.enabled", isVaultIntegration);
        vaultExchangeRate = settings.getDouble("vault-integration.exchange-rate", 0.02);
        settings.set("vault-integration.exchange-rate", vaultExchangeRate);
        settings.setComments("vault-integration.exchange-rate", List.of("The sum of score points is going to be multiplied with this number, before depositing the result.",
                "points * exchange-rate = amount deposited"));

        try {
            settings.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isParallelLoad() {
        return isParallelLoad;
    }

    public static boolean isVaultIntegration() {
        return isVaultIntegration;
    }

    public static void disableVaultIntegration() {
        isVaultIntegration = false;
    }

    public static double getVaultExchangeRate() {
        return vaultExchangeRate;
    }
}
