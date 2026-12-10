package dev.gyongyosi.dbm.spigot.language;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.CodeSource;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.logging.Level;
import java.util.regex.Pattern;

public class LanguageHelper {
    private static final String PRIMARY = "primary";
    private static final String SECONDARY = "secondary";
    private static final String ENGLISH = "en";

    private static final Pattern LANG_FILE = Pattern.compile("^[a-z]{2}(-[A-Z]{2})?.yml$");

    private LanguageHelper() {

    }

    private static List<String> getLanguageFiles() {
        List<String> files = new ArrayList<>();
        try {
            CodeSource codeSource = LanguageHelper.class.getProtectionDomain().getCodeSource();
            if (codeSource != null) {
                URL jarUrl = codeSource.getLocation();
                Path jarPath = Paths.get(jarUrl.toURI());

                try (JarFile jarFile = new JarFile(jarPath.toFile())) {
                    Enumeration<JarEntry> entries = jarFile.entries();
                    while (entries.hasMoreElements()) {
                        JarEntry entry = entries.nextElement();
                        if (!entry.isDirectory() && LANG_FILE.matcher(entry.getName()).matches()) {
                            files.add(entry.getName());
                        }
                    }
                }
            } else {
                throw new IllegalStateException();
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return files;
    }

    /***
     * Updates the language files.
     * @param plugin Your JavaPlugin instance.
     */
    public static void updateTextsYaml(JavaPlugin plugin) {
        for (String resourcePath : getLanguageFiles()) {
            plugin.saveResource(resourcePath, true);
            LanguageHelper.updateTexts(plugin, YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder() + "/" + resourcePath)), resourcePath);
            File f = new File(plugin.getDataFolder() + "/" + resourcePath);
            f.delete();
        }
    }

    private static void updateTexts(JavaPlugin plugin, YamlConfiguration newConfig, String fileName) {
        YamlConfiguration currentConfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder() + "/language/" + fileName));
        for (String key : newConfig.getKeys(false))
            currentConfig.set(key, null);
        for (String key : newConfig.getKeys(true)) {
            currentConfig.set(key, newConfig.get(key));
        }
        try {
            currentConfig.save(new File(plugin.getDataFolder() + "/language/" + fileName));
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

        ((LanguageManagerImpl) LanguageManager.getInstance()).setLocales(
                new Locale.Builder().setLanguage(primary).build(),
                new Locale.Builder().setLanguage(secondary).build());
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
