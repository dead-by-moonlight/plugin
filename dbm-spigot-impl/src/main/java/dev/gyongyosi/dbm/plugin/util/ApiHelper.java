package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.main.game.ItemWrapper;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectWrapper;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class ApiHelper {
    private static final Map<JavaPlugin, ComponentOwner> ownerMap = new HashMap<>();

    public static ComponentOwner getComponentOwner(JavaPlugin plugin) {
        ComponentOwner o = ownerMap.get(plugin);
        if (o != null)
            return o;
        o = new ComponentOwner(plugin.getLogger(), getConfig(plugin, "/config/perks.yml"), getConfig(plugin, "/config/items.yml"), getConfig(plugin, "/config/gamecomponents.yml"), getConfig(plugin, "/config/worldobjects.yml"));
        ownerMap.put(plugin, o);
        return o;
    }

    private static Map<String, Object> getConfig(JavaPlugin plugin, String path) {
        File f = new File(plugin.getDataFolder() + path);
        if (f.exists()) {
            YamlConfiguration c = YamlConfiguration.loadConfiguration(f);
            return c.getValues(true);
        }
        else {
            return null;
        }
    }

    public static PerkWrapper getPerkWrapper(Class<? extends Perk> perkClass) throws ConstructorException {
        return new PerkWrapper(DeadByMoonlightAPI.getOwner(perkClass).orElseThrow(), (Perk) instantiateComponent(perkClass));
    }

    public static ItemWrapper getItemWrapper(Class<? extends Item> itemClass) throws ConstructorException {
        return new ItemWrapper(DeadByMoonlightAPI.getOwner(itemClass).orElseThrow(), (Item) instantiateComponent(itemClass));
    }

    public static WorldObjectWrapper getWorldObjectWrapper(Class<? extends WorldObject> worldObjectClass, BlockCoordinate blockCoordinate) throws ConstructorException {
        return new WorldObjectWrapper(DeadByMoonlightAPI.getOwner(worldObjectClass).orElseThrow(), (WorldObject) instantiateComponent(worldObjectClass), blockCoordinate);
    }

    private static Object instantiateComponent(Class<?> componentClass) throws ConstructorException {
        try {
            return componentClass.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new ConstructorException("Empty constructor not found for class: '"+ componentClass.getName() + "'.", e);
        }
    }

}
