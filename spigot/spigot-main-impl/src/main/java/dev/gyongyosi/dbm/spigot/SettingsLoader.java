package dev.gyongyosi.dbm.spigot;

import dev.gyongyosi.dbm.main.onboarding.OnboardingStatusEnum;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class SettingsLoader {

    private static boolean isParallelLoad = true;
    private static boolean isVaultIntegration = false;
    private static OnboardingStatusEnum onboardingStatus = OnboardingStatusEnum.ALL;
    private static double vaultExchangeRate = 50;

    private SettingsLoader() {}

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
        isParallelLoad = settings.getBoolean("parallel.load", isParallelLoad);
        settings.set("parallel.load", isParallelLoad);

        isVaultIntegration = settings.getBoolean("vault-integration.enabled", isVaultIntegration);
        settings.set("vault-integration.enabled", isVaultIntegration);
        vaultExchangeRate = settings.getDouble("vault-integration.exchange-rate", 0.02);
        settings.set("vault-integration.exchange-rate", vaultExchangeRate);
        settings.setComments("vault-integration.exchange-rate", List.of("The sum of score points is going to be multiplied with this number, before depositing the result.",
                "points * exchange-rate = amount deposited"));

        var onboarding = settings.getString("onboarding", OnboardingStatusEnum.ALL.toString());
        settings.setComments("onboarding", List.of(
                "The player onboarding consists of two systems:",
                "- Tips: Gives each player a tip when the Trial starts",
                "- Advisor: Gives a player recommendations based on gameplay behaviour",
                "Valid values for this setting: \"ALL\", \"TIPS_ONLY\", \"ADVISOR_ONLY\", \"NONE\""));
        try {
            onboardingStatus = OnboardingStatusEnum.valueOf(onboarding.toUpperCase());
        } catch (IllegalArgumentException e) {
            onboardingStatus = OnboardingStatusEnum.ALL;
            plugin.getLogger().warning("Invalid onboarding status: " + onboarding + ", defaulting to ALL.");
        }
        settings.set("onboarding", onboardingStatus.toString());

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

    public static OnboardingStatusEnum getOnboardingStatus() {
        return onboardingStatus;
    }
}
