package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.plugin.language.PluginLanguageFile;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class DbmPluginHelper {
    private static final Map<JavaPlugin, ComponentOwner> ownerMap = new HashMap<>();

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
        ComponentOwner o = ownerMap.get(plugin);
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

        o = new ComponentOwner(plugin.getLogger(), Collections.unmodifiableList(list), getConfig(plugin, "dbm/perks.yml"), getConfig(plugin, "dbm/items.yml"), getConfig(plugin, "dbm/gamecomponents.yml"), getConfig(plugin, "dbm/worldobjects.yml"), getConfig(plugin, "dbm/statuseffects.yml"));
        ownerMap.put(plugin, o);


        return o;
    }

    private static Map<String, Object> getConfig(JavaPlugin plugin, String path) {
        InputStream is = plugin.getResource(path);
        if (is != null) {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(is));
            return createNestedMapFromMap(c.getValues(true));
        } else {
            return null;
        }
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
