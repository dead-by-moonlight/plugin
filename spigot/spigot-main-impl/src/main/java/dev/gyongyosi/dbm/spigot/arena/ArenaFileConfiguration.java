package dev.gyongyosi.dbm.spigot.arena;

import com.google.common.base.Preconditions;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class ArenaFileConfiguration extends YamlConfiguration {

    private Map<String, Object> config;

    public static ArenaFileConfiguration loadConfiguration(File file) {
        Preconditions.checkArgument(file != null, "File cannot be null");
        ArenaFileConfiguration config = new ArenaFileConfiguration();

        try {
            config.load(file);
        } catch (FileNotFoundException var3) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot find {}" + file, var3);
        } catch (IOException | InvalidConfigurationException var4) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot load " + file, var4);
        }

        return config;
    }

    @Override
    public Map<String, Object> getValues(boolean deep) {
        config = createNestedMapFromValues(super.getValues(true));
        Map<String, Object> convertedMap = new NestedLinkedHashMap();
        config.keySet().forEach(k -> convertedMap.put(k, convert(config.get(k))));
        return convertedMap;
    }

    private NestedLinkedHashMap createNestedMapFromValues(Map<String, Object> map) {
        NestedLinkedHashMap newNodes = new NestedLinkedHashMap();
        for (var e : map.entrySet()) {
            if (!(map.get(e.getKey()) instanceof MemorySection)) {
                newNodes.put(e.getKey(), e.getValue());
            }
        }
        return newNodes;
    }

    private Object convert(Object object) {
        if (object instanceof Location l) {
            return new Position(l.getWorld().getName(), l.getX(), l.getY(), l.getZ(), l.getYaw(), l.getPitch());
        } else if (object instanceof List<?> list) {
            if (list.isEmpty())
                return null;
            else if (list.get(0) instanceof Location) {
                List<Position> l = new ArrayList<>();
                list.stream()
                        .map(o -> (Location) o)
                        .forEach(o -> l.add(new Position(o.getWorld().getName(), o.getX(), o.getY(), o.getZ(), o.getYaw(), o.getPitch())));
                return l;
            }
        }

        return object;
    }

    public static void setYaml(YamlConfiguration yaml, String path, Object value) {
        if (value instanceof Position p) {
            value = SpigotConverter.getInstance().toLocation(p);
        } else if (value instanceof List<?> list) {
            if (list.isEmpty())
                value = null;
            else if (list.get(0) instanceof Position) {
                value = list.stream()
                        .map(o -> (SpigotConverter.getInstance().toLocation((Position) o)))
                        .toList();
            }
        }
        yaml.set(path, value);
    }
}
