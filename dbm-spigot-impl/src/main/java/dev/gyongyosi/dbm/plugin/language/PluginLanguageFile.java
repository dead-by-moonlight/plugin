package dev.gyongyosi.dbm.plugin.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Represents a language file.
 */
public class PluginLanguageFile implements LanguageFile {

    private final JavaPlugin plugin;
    private final Locale language;
    private MemoryConfiguration configuration;

    /**
     * Creates the PluginLanguageFile instance of the provided plugin.
     *
     * @param plugin   The plugin instance.
     * @param language The language (and file name without the file extension) of the language file.
     */
    public PluginLanguageFile(JavaPlugin plugin, String language) {
        if (Arrays.stream(Locale.getISOLanguages()).noneMatch(l -> l.equals(language)))
            throw new IllegalArgumentException("Language '" + language + "' is not supported.");
        this.plugin = plugin;
        this.language = new Locale(language);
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
    public Locale getLanguage() {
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
}
