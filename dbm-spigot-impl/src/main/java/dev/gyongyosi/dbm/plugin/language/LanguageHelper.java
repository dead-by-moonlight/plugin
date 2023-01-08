package dev.gyongyosi.dbm.plugin.language;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class LanguageHelper {

    public static String getString(String path) {
        Optional<String> string = LanguageManager.getString(path);
        if (string.isPresent())
            return string.get();
        Bukkit.getLogger().warning("Text was not found in neither languages: " + path);
        return "<Text not found>";
    }

    public static List<String> getStringList(String path) {
        Optional<List<String>> string = LanguageManager.getStringList(path);
        if (string.isPresent())
            return string.get();
        Bukkit.getLogger().warning("Text list was not found in neither languages: " + path);
        return List.of("<Text not found>");
    }

    /***
     * Updates the texts.yml file in the config folder. It essentially copies all key-value pairs read from the file provided by resourcePath.
     * @param plugin Your JavaPlugin instance.
     * @param resourcePath The text file's path within the .jar file.
     */
    public static void updateTextsYaml(JavaPlugin plugin, String resourcePath){
        plugin.saveResource(resourcePath, true);
        new File(plugin.getDataFolder(), "config").mkdirs();
        LanguageHelper.updateTexts(plugin, YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder() + "/" + resourcePath)));
        File f = new File(plugin.getDataFolder() + "/" + resourcePath);
        f.delete();
    }

    private static void updateTexts(JavaPlugin plugin, YamlConfiguration newConfig) {
        YamlConfiguration currentConfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder() + "/language/english.yml"));
        for (String key : newConfig.getKeys(false))
            currentConfig.set(key, null);
        for (String key : newConfig.getKeys(true)){
            currentConfig.set(key, newConfig.get(key));
        }
        try {
            currentConfig.save(new File(plugin.getDataFolder() + "/language/english.yml"));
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
        if(lang.contains("primary")) {
            primary = lang.getString("primary");
        }
        else {
            lang.set("primary", "english");
            primary = "english";
        }
        if (lang.contains("secondary")) {
            secondary = lang.getString("secondary");
        }
        else {
            lang.set("secondary", "english");
            secondary = "english";
        }
        LanguageManager.setPrimary(primary);
        LanguageManager.setSecondary(secondary);
        try {
            lang.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
