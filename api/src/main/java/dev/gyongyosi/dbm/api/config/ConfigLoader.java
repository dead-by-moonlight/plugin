package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.exception.ConfigException;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConfigLoader<T extends ComponentConfig> {

    private final Logger logger;
    private final Map<String, Object> config;
    private final Class<T> clazz;

    public ConfigLoader(Logger logger, Class<T> clazz, Map<String, Object> config) {
        this.logger = logger;
        this.clazz = clazz;
        this.config = config;
    }

    public List<T> getConfigs() {
        List<T> configs = new ArrayList<>();
        if (config == null)
            return new ArrayList<>();

        List<String> rootKeys = config.keySet().stream()
                .map(x -> x.split("\\.")[0])
                .distinct()
                .toList();
        for (String key : rootKeys) {
            try {
                Map<String, Object> objectConfig;
                if (config.get(key) instanceof Map m) {
                    objectConfig = m;
                } else {
                    objectConfig = new NestedLinkedHashMap();
                    config.keySet().stream()
                            .filter(k -> k.startsWith(key))
                            .forEach(k -> objectConfig.put(k.substring(key.length() + 1), config.get(k)));
                }

                try {
                    configs.add(clazz.getConstructor(String.class, Map.class).newInstance(key, objectConfig));
                } catch (InstantiationException | IllegalAccessException |
                         NoSuchMethodException e) {
                    throw new IllegalArgumentException(e);
                } catch (InvocationTargetException e) {
                    throw new ConfigException("An unknown error occurred while instantiating the Config class. Is the config valid?", e);
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Could not load configuration '" + key + "'.", e);
            }
        }
        return configs;
    }
}
