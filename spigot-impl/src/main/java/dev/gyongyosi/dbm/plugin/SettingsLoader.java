package dev.gyongyosi.dbm.plugin;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class SettingsLoader {

    private static boolean isParallelLoad = true;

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

        try {
            settings.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isParallelLoad() {
        return isParallelLoad;
    }
}
