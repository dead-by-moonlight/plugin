package dev.gyongyosi.dbm.plugin.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Represents a language file.
 */
public class PluginLanguageFile implements LanguageFile {

    private final JavaPlugin plugin;
    private final String language;
    private MemoryConfiguration configuration;

    /**
     * Creates the PluginLanguageFile instance of the provided plugin.
     *
     * @param plugin   The plugin instance.
     * @param language The language (and file name without the file extension) of the language file.
     */
    public PluginLanguageFile(JavaPlugin plugin, String language) {
        this.plugin = plugin;
        this.language = language;
        configuration = YamlConfiguration.loadConfiguration(getConfigFile(language));
    }

    private File getConfigFile(String language) {
        new File(plugin.getDataFolder(), "language").mkdirs();
        File file = new File(plugin.getDataFolder() + "/language/" + language + ".yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return file;
    }

    @Override
    public String getLanguage() {
        return language;
    }

    @Override
    public Optional<String> getString(String path) {
        return Optional.ofNullable(configuration.getString(path));
    }

    @Override
    public Optional<List<String>> getStringList(String path) {
        List<String> string = configuration.getStringList(path);
        if (string.size() > 0)
            return Optional.of(string);
        return Optional.empty();
    }

    /**
     * Reloads the .yml file from the disk.
     */
    @Override
    public void reloadFile() {
        configuration = YamlConfiguration.loadConfiguration(getConfigFile(language));
    }
}
