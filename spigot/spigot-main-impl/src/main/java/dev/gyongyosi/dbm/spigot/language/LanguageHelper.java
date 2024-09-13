package dev.gyongyosi.dbm.spigot.language;

import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.logging.Level;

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

    public static void importMissingTextsToOtherLanguages(DbmPlugin plugin, MemoryConfiguration root) {
        try (var stream = Files.list(Path.of(plugin.getDataFolder() + "/language/"))) {
            for (var file : stream
                    .filter(Files::isRegularFile)
                    .filter(p -> Arrays.asList(Locale.getISOLanguages()).contains(
                            p.getFileName().toString().substring(0, p.getFileName().toString().lastIndexOf('.'))))
                    .map(Path::toString)
                    .map(File::new)
                    .toList()) {
                if (updateFile(file, root)) {
                    plugin.getLogger().info("Language file '" + file.getName() + "' was updated.");
                }
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to import new paths to existing language files.", e);
        }
    }

    private static boolean updateFile(File file, MemoryConfiguration root) throws IOException {
        boolean result = false;
        var yaml = YamlConfiguration.loadConfiguration(file);
        // Import missing entries
        for (var entry : root.getValues(true).entrySet()) {
            if (yaml.get(entry.getKey()) == null) {
                yaml.set(entry.getKey(), entry.getValue());
                result = true;
            }
        }
        // Delete non-existent (removed) entries
        for (var key : yaml.getValues(true).keySet()) {
            if (root.get(key) == null) {
                yaml.set(key, null);
                result = true;
            }
        }
        yaml.save(file);
        return result;
    }
}
