package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.main.game.ItemWrapper;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class ApiHelper {
    private static final Map<JavaPlugin, ComponentOwner> ownerMap = new HashMap<>();

    public static ComponentOwner getComponentOwner(JavaPlugin plugin) {
        ComponentOwner o = ownerMap.get(plugin);
        if (o != null)
            return o;
        o = new ComponentOwner(plugin.getLogger(), getConfig(plugin, "dbm/perks.yml"), getConfig(plugin, "dbm/items.yml"), getConfig(plugin, "dbm/gamecomponents.yml"), getConfig(plugin, "dbm/worldobjects.yml"));
        ownerMap.put(plugin, o);
        return o;
    }

    private static Map<String, Object> getConfig(JavaPlugin plugin, String path) {
        InputStream is = plugin.getResource(path);
        if (is != null) {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(is));
            return getConfigs(c.getValues(true));
        }
        else {
            return null;
        }
    }

    public static Map<String, Object> getConfigs(Map<String, Object> node) {
        Map<String, Object> newNodes = new NestedLinkedHashMap();
        for (String key : node.keySet()) {
            if (!(node.get(key) instanceof MemorySection)) {
                newNodes.put(key, node.get(key));
            }
        }
        return newNodes;
    }

    public static PerkWrapper getPerkWrapper(Class<? extends Perk> perkClass) throws ConstructorException {
        return new PerkWrapper(DeadByMoonlightAPI.getOwner(perkClass).orElseThrow(), (Perk) instantiateComponent(perkClass));
    }

    public static ItemWrapper getItemWrapper(Class<? extends Item> itemClass) throws ConstructorException {
        return new ItemWrapper(DeadByMoonlightAPI.getOwner(itemClass).orElseThrow(), (Item) instantiateComponent(itemClass));
    }

    private static Object instantiateComponent(Class<?> componentClass) throws ConstructorException {
        try {
            return componentClass.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new ConstructorException("Empty constructor not found for class: '"+ componentClass.getName() + "'.", e);
        }
    }
}
