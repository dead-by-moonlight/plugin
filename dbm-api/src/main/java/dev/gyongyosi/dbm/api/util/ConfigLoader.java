package dev.gyongyosi.dbm.api.util;

import dev.gyongyosi.dbm.api.exception.ConfigException;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigLoader<T> {

    private final Map<String, Object> config;
    private final Class<T> clazz;

    public ConfigLoader(Class<T> clazz, Map<String, Object> config) {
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
                throw new ConfigException("Could not initialize the configuration class. Please make sure the configuration file contains every required field.", e);
            }
        }
        return configs;
    }
}
