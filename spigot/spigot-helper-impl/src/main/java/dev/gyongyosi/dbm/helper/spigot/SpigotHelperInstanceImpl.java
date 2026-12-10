package dev.gyongyosi.dbm.helper.spigot;

import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.extension.ExtensionBuilder;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.helper.spigot.exception.FileException;
import dev.gyongyosi.dbm.helper.spigot.language.PluginLanguageFile;
import dev.gyongyosi.dbm.helper.spigot.util.Converter;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class SpigotHelperInstanceImpl implements SpigotHelperInstance {
    private final Map<JavaPlugin, Extension> extensions = new ConcurrentHashMap<>();
    private static final Map<Class<? extends ComponentConfig>, Set<String>> NOT_EXPORTED_PATHS = new HashMap<>();
    private static final String CLASSPATH = "classpath";
    private static final SpigotConverter CONVERTER = new Converter();
    static {
        NOT_EXPORTED_PATHS.put(GameComponentConfig.class, Set.of(CLASSPATH));
        NOT_EXPORTED_PATHS.put(ItemConfig.class, Set.of(CLASSPATH));
        NOT_EXPORTED_PATHS.put(WorldObjectConfig.class, Set.of(CLASSPATH));
        NOT_EXPORTED_PATHS.put(StatusEffectConfig.class, Set.of(CLASSPATH, "playerTypes"));
        NOT_EXPORTED_PATHS.put(PerkConfig.class, Set.of(CLASSPATH, "playerTypes", "totemAmount", "boonPerk"));
    }

    @Override
    public Extension getExtension(JavaPlugin plugin) {
        return extensions.computeIfAbsent(plugin, this::loadExtension);
    }

    private Extension loadExtension(JavaPlugin plugin) {
        List<LanguageFile> list = new ArrayList<>();

        File folder = new File(plugin.getDataFolder(), "language");
        if (!folder.exists())
            throw new IllegalStateException(plugin.getName() + " does not have a language folder.");

        for (File f : folder.listFiles()) {
            if (f.getName().endsWith("yml")) {
                String lang = f.getName().substring(0, f.getName().length() - 4);
                LanguageFile lf = new PluginLanguageFile(plugin, lang);
                list.add(lf);
            }
        }

        return new ExtensionBuilder(plugin.getLogger())
                .addLanguageFiles(list)
                .setConfig(PerkConfig.class, getConfig(plugin, "dbm/perks.yml", PerkConfig.class))
                .setConfig(ItemConfig.class, getConfig(plugin, "dbm/items.yml", ItemConfig.class))
                .setConfig(GameComponentConfig.class, getConfig(plugin, "dbm/gamecomponents.yml", GameComponentConfig.class))
                .setConfig(WorldObjectConfig.class, getConfig(plugin, "dbm/worldobjects.yml", WorldObjectConfig.class))
                .setConfig(StatusEffectConfig.class, getConfig(plugin, "dbm/statuseffects.yml", StatusEffectConfig.class))
                .build();
    }

    private Map<String, Object> getConfig(JavaPlugin plugin, String path, Class<? extends ComponentConfig> clazz) {
        InputStream is = plugin.getResource(path);
        if (is != null) {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(is));
            File customizableConfig = new File(plugin.getDataFolder(), "config/" + getFileName(path));
            if (!customizableConfig.exists()) {
                plugin.getLogger().log(Level.INFO, "Customizable config file was not found for file {0}, creating one with the default values.", path);
                saveNewCustomizableConfig(customizableConfig, c, clazz);
                return getConfig(plugin, path, clazz);
            } else {
                YamlConfiguration custom = YamlConfiguration.loadConfiguration(customizableConfig);
                loadCustomizedConfig(c, custom, clazz);
                return createNestedMapFromConfiguration(c);
            }
        } else {
            return null;
        }
    }

    private void loadCustomizedConfig(YamlConfiguration c, YamlConfiguration custom, Class<? extends ComponentConfig> clazz) {
        removeNotExportedValues(custom, clazz);
        for (var entry : custom.getValues(true).entrySet()) {
            if (!(entry.getValue() instanceof MemorySection)) {
                c.set(entry.getKey(), entry.getValue());
            }
        }
    }

    private void saveNewCustomizableConfig(File f, YamlConfiguration c, Class<? extends ComponentConfig> clazz) {
        removeNotExportedValues(c, clazz);
        try {
            c.save(f);
        } catch (IOException e) {
            throw new FileException(e);
        }
    }

    private void removeNotExportedValues(MemoryConfiguration c, Class<? extends ComponentConfig> clazz) {
        for (var entry : c.getValues(false).entrySet()) {
            for (var subEntry : ((MemorySection)entry.getValue()).getValues(false).entrySet()) {
                if (NOT_EXPORTED_PATHS.get(clazz).contains(subEntry.getKey()))
                    c.set(entry.getKey() + "." + subEntry.getKey(), null);
            }
        }
    }

    private String getFileName(String path) {
        var s = path.split("/");
        return s[s.length - 1];
    }

    @Override
    public NestedLinkedHashMap createNestedMapFromConfiguration(MemoryConfiguration c) {
        NestedLinkedHashMap newNodes = new NestedLinkedHashMap();
        for (var e : c.getValues(true).entrySet()) {
            if (!(c.get(e.getKey()) instanceof MemorySection)) {
                newNodes.put(e.getKey(), e.getValue());
            }
        }
        return newNodes;
    }

    @Override
    public SpigotConverter getSpigotConverter() {
        return CONVERTER;
    }
}
