package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.plugin.exception.FileException;
import dev.gyongyosi.dbm.plugin.language.PluginLanguageFile;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class DbmPluginHelper {
    private static final Map<JavaPlugin, ComponentOwner> OWNER_MAP = new HashMap<>();
    private static final Map<ComponentTypeEnum, Set<String>> NOT_EXPORTED_PATHS = new EnumMap<>(ComponentTypeEnum.class);

    static {
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.GAME_COMPONENT, Set.of("classpath"));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.ITEM, Set.of("classpath"));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.WORLD_OBJECT, Set.of("classpath"));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.STATUS_EFFECT, Set.of("classpath", "playerTypes"));
        NOT_EXPORTED_PATHS.put(ComponentTypeEnum.PERK, Set.of("classpath", "playerTypes", "totemAmount", "boonPerk"));
    }

    private DbmPluginHelper() {

    }

    /**
     * Creates the ComponentOwner from your JavaPlugin instance. Before calling this method, please make sure that the
     * configuration files are in their proper places. The following structure must be used if you intend to use this method:
     *
     * <ul>
     *     <li>
     *         Inside the plugin's jar file:
     *         <ul>
     *             <li>
     *                 dbm
     *                 <ul>
     *                     <li>gameobjects.yml (if you add custom GameObjects)</li>
     *                     <li>items.yml (if you add custom Items)</li>
     *                     <li>perks.yml (if you add custom Perks)</li>
     *                     <li>worldobjects.yml (if you add custom WorldObjects)</li>
     *                 </ul>
     *             </li>
     *         </ul>
     *     </li>
     *     <li>
     *         Outside the plugin's jar file:
     *         <ul>
     *             plugins
     *               <ul>
     *                    <li>your-plugin's-data-folder
     *                        <ul>
     *                            <li>
     *                                language
     *                                <ul>
     *                                    <li>en.yml</li>
     *                                    <li>other-language-files-if-needed.yml</li>
     *                                </ul>
     *
     *                    </li>
     *                       </ul>
     *                    </li>
     *            </ul>
     *         </ul>
     *
     *     </li>
     * </ul>
     *
     * @param plugin The main plugin object
     * @return The ComponentOwner representing the plugin
     */
    public static ComponentOwner getComponentOwner(JavaPlugin plugin) {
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

        o = new ComponentOwner(plugin.getLogger(), Collections.unmodifiableList(list),
                getConfig(plugin, "dbm/perks.yml", ComponentTypeEnum.PERK),
                getConfig(plugin, "dbm/items.yml", ComponentTypeEnum.ITEM),
                getConfig(plugin, "dbm/gamecomponents.yml", ComponentTypeEnum.GAME_COMPONENT),
                getConfig(plugin, "dbm/worldobjects.yml", ComponentTypeEnum.WORLD_OBJECT),
                getConfig(plugin, "dbm/statuseffects.yml", ComponentTypeEnum.STATUS_EFFECT));
        OWNER_MAP.put(plugin, o);


        return o;
    }

    private static Map<String, Object> getConfig(JavaPlugin plugin, String path, ComponentTypeEnum type) {
        InputStream is = plugin.getResource(path);
        if (is != null) {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(is));
            File customizableConfig = new File(plugin.getDataFolder(), "config/" + getFileName(path));
            if (!customizableConfig.exists()) {
                plugin.getLogger().info("Customizable config file was not found for file '" + path + "', creating one with the default values.");
                saveNewCustomizableConfig(customizableConfig, c, type);
                return getConfig(plugin, path, type);
            } else {
                YamlConfiguration custom = YamlConfiguration.loadConfiguration(customizableConfig);
                loadCustomizedConfig(c, custom, type);
                return createNestedMapFromMap(c.getValues(true));
            }
        } else {
            return null;
        }
    }

    private static void loadCustomizedConfig(YamlConfiguration c, YamlConfiguration custom, ComponentTypeEnum type) {
        removeNotExportedValues(custom, type);
        for (var entry : custom.getValues(true).entrySet()) {
            if (!(entry.getValue() instanceof MemorySection)) {
                c.set(entry.getKey(), entry.getValue());
            }
        }
    }

    private static void saveNewCustomizableConfig(File f, YamlConfiguration c, ComponentTypeEnum type) {
        removeNotExportedValues(c, type);
        try {
            c.save(f);
        } catch (IOException e) {
            throw new FileException(e);
        }
    }

    private static void removeNotExportedValues(MemoryConfiguration c, ComponentTypeEnum type) {
        for (var entry : c.getValues(false).entrySet()) {
            for (var subEntry : ((MemorySection)entry.getValue()).getValues(false).entrySet()) {
                if (NOT_EXPORTED_PATHS.get(type).contains(subEntry.getKey()))
                    c.set(entry.getKey() + "." + subEntry.getKey(), null);
            }
        }
    }

    private static String getFileName(String path) {
        var s = path.split("/");
        return s[s.length - 1];
    }

    public static NestedLinkedHashMap createNestedMapFromMap(Map<String, Object> node) {
        NestedLinkedHashMap newNodes = new NestedLinkedHashMap();
        for (var e : node.entrySet()) {
            if (!(node.get(e.getKey()) instanceof MemorySection)) {
                newNodes.put(e.getKey(), e.getValue());
            }
        }
        return newNodes;
    }
}
