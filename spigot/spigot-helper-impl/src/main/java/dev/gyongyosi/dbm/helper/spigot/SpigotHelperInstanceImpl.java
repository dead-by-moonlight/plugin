package dev.gyongyosi.dbm.helper.spigot;

import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;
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
import java.util.logging.Level;

public class SpigotHelperInstanceImpl implements SpigotHelperInstance {
    private static final Map<JavaPlugin, ComponentOwner> OWNER_MAP = new HashMap<>();
    private static final Map<ComponentTypeEnum, Set<String>> NOT_EXPORTED_PATHS = new EnumMap<>(ComponentTypeEnum.class);
    private static final String CLASSPATH = "classpath";
    private static final SpigotConverter CONVERTER = new Converter();
    static {
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.GAME_COMPONENT, Set.of(CLASSPATH));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.ITEM, Set.of(CLASSPATH));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.WORLD_OBJECT, Set.of(CLASSPATH));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.STATUS_EFFECT, Set.of(CLASSPATH, "playerTypes"));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.PERK, Set.of(CLASSPATH, "playerTypes", "totemAmount", "boonPerk"));
    }

    @Override
    public ComponentOwner getComponentOwner(JavaPlugin plugin) {
        ComponentOwner o = OWNER_MAP.get(plugin);
        if (o != null)
            return o;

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

        o = new ComponentOwnerBuilder(plugin.getLogger())
                .addLanguageFiles(list)
                .setConfig(PerkConfig.class, getConfig(plugin, "dbm/perks.yml", ComponentTypeEnum.PERK))
                .setConfig(ItemConfig.class, getConfig(plugin, "dbm/items.yml", ComponentTypeEnum.ITEM))
                .setConfig(GameComponentConfig.class, getConfig(plugin, "dbm/gamecomponents.yml", ComponentTypeEnum.GAME_COMPONENT))
                .setConfig(WorldObjectConfig.class, getConfig(plugin, "dbm/worldobjects.yml", ComponentTypeEnum.WORLD_OBJECT))
                .setConfig(StatusEffectConfig.class, getConfig(plugin, "dbm/statuseffects.yml", ComponentTypeEnum.STATUS_EFFECT))
                .build();
        OWNER_MAP.put(plugin, o);
        return o;
    }

    private Map<String, Object> getConfig(JavaPlugin plugin, String path, ComponentTypeEnum type) {
        InputStream is = plugin.getResource(path);
        if (is != null) {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(is));
            File customizableConfig = new File(plugin.getDataFolder(), "config/" + getFileName(path));
            if (!customizableConfig.exists()) {
                plugin.getLogger().log(Level.INFO, "Customizable config file was not found for file '{0}', creating one with the default values.", path);
                saveNewCustomizableConfig(customizableConfig, c, type);
                return getConfig(plugin, path, type);
            } else {
                YamlConfiguration custom = YamlConfiguration.loadConfiguration(customizableConfig);
                loadCustomizedConfig(c, custom, type);
                return createNestedMapFromConfiguration(c);
            }
        } else {
            return null;
        }
    }

    private void loadCustomizedConfig(YamlConfiguration c, YamlConfiguration custom, ComponentTypeEnum type) {
        removeNotExportedValues(custom, type);
        for (var entry : custom.getValues(true).entrySet()) {
            if (!(entry.getValue() instanceof MemorySection)) {
                c.set(entry.getKey(), entry.getValue());
            }
        }
    }

    private void saveNewCustomizableConfig(File f, YamlConfiguration c, ComponentTypeEnum type) {
        removeNotExportedValues(c, type);
        try {
            c.save(f);
        } catch (IOException e) {
            throw new FileException(e);
        }
    }

    private void removeNotExportedValues(MemoryConfiguration c, ComponentTypeEnum type) {
        for (var entry : c.getValues(false).entrySet()) {
            for (var subEntry : ((MemorySection)entry.getValue()).getValues(false).entrySet()) {
                if (NOT_EXPORTED_PATHS.get(type).contains(subEntry.getKey()))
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
