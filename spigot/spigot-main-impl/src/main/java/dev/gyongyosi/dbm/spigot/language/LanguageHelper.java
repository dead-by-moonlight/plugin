package dev.gyongyosi.dbm.spigot.language;

import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class LanguageHelper {
    private static final String PRIMARY = "primary";
    private static final String SECONDARY = "secondary";
    private static final String ENGLISH = "en";

    private LanguageHelper() {

    }

    /***
     * Updates the texts.yml file in the config folder. It essentially copies all key-value pairs read from the file provided by resourcePath.
     * @param plugin Your JavaPlugin instance.
     * @param resourcePath The text file's path within the .jar file.
     */
    public static void updateTextsYaml(JavaPlugin plugin, String resourcePath) {
        plugin.saveResource(resourcePath, true);
        new File(plugin.getDataFolder(), "config").mkdirs();
        LanguageHelper.updateTexts(plugin, YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder() + "/" + resourcePath)));
        File f = new File(plugin.getDataFolder() + "/" + resourcePath);
        f.delete();
    }

    private static void updateTexts(JavaPlugin plugin, YamlConfiguration newConfig) {
        YamlConfiguration currentConfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder() + "/language/en.yml"));
        for (String key : newConfig.getKeys(false))
            currentConfig.set(key, null);
        for (String key : newConfig.getKeys(true)) {
            currentConfig.set(key, newConfig.get(key));
        }
        try {
            currentConfig.save(new File(plugin.getDataFolder() + "/language/en.yml"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void createAndLoadConfig(DbmPlugin dbmPlugin) {
        new File(dbmPlugin.getDataFolder(), "config").mkdirs();
        File file = new File(dbmPlugin.getDataFolder() + "/config/language.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        YamlConfiguration lang = YamlConfiguration.loadConfiguration(file);
        String primary, secondary;
        if (lang.contains(PRIMARY)) {
            primary = lang.getString(PRIMARY);
        } else {
            lang.set(PRIMARY, ENGLISH);
            primary = ENGLISH;
        }
        if (lang.contains(SECONDARY)) {
            secondary = lang.getString(SECONDARY);
        } else {
            lang.set(SECONDARY, ENGLISH);
            secondary = ENGLISH;
        }
        var languages = Arrays.asList(Locale.getISOLanguages());

        if (!languages.contains(primary)) {
            dbmPlugin.getLogger().warning("Primary language '" + primary + "' does not exist. Please use only ISO 639-1 (two letter) codes. Defaulting to 'en'.");
            primary = ENGLISH;
        }
        if (!languages.contains(secondary)) {
            dbmPlugin.getLogger().warning("Secondary language '" + secondary + "' does not exist. Please use only ISO 639-1 (two letter) codes. Defaulting to 'en'.");
            secondary = ENGLISH;
        }

        LanguageManagerImpl.setPrimary(new Locale.Builder().setLanguage(primary).build());
        LanguageManagerImpl.setSecondary(new Locale.Builder().setLanguage(secondary).build());
        try {
            lang.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
