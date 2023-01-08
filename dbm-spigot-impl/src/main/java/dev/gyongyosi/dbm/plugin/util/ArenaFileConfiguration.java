package dev.gyongyosi.dbm.plugin.util;

import com.google.common.base.Preconditions;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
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
        } catch (IOException | InvalidConfigurationException var4) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot load " + file, var4);
        }

        return config;
    }

    @Override
    public Map<String, Object> getValues(boolean deep) {
        config = super.getValues(deep);
        Map<String, Object> convertedMap = new HashMap<>();
        config.keySet().forEach(k -> convertedMap.put(k, convert(config.get(k))));
        return convertedMap;
    }

    private Object convert(Object object) {
        if (object instanceof Point p) {
            return p.toBlockCoordinate((String)config.get("worldname"));
        }
        else if (object instanceof List<?> list) {
            if (list.isEmpty())
                return null;
            else if (list.get(0) instanceof Point) {
                List<BlockCoordinate> l = new ArrayList<>();
                list.forEach(o -> l.add(((Point)o).toBlockCoordinate((String)config.get("worldname"))));
                return l;
            }
        }

        return object;
    }

    public static void setYaml(YamlConfiguration yaml, String path, Object value) {
        if (value instanceof BlockCoordinate b) {
            value = new Point(b);
        }
        else if (value instanceof List<?> list) {
            if (list.isEmpty())
                value = null;
            else if (list.get(0) instanceof BlockCoordinate) {
                value = list.stream()
                        .map(o -> new Point((BlockCoordinate)o))
                        .toList();
            }
        }
        yaml.set(path, value);
    }
}
