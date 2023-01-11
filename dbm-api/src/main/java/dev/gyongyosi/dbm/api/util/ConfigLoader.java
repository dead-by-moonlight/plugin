package dev.gyongyosi.dbm.api.util;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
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

        List<String> rootKeys = config.keySet().stream().map(x -> x.split("\\.")[0]).distinct().toList();
        for (String key : rootKeys) {
            Map<String, Object> objectConfig = new HashMap<>();
            List<String> keys = config.keySet().stream().filter(x -> x.contains(key)).filter(x -> !x.equals(key)).toList();
            keys.forEach(s -> objectConfig.put(s.substring(s.indexOf(".") + 1), config.get(s)));
            try {
                configs.add(clazz.getConstructor(String.class, Map.class).newInstance(key, objectConfig));
            } catch (InstantiationException | IllegalAccessException |
                     NoSuchMethodException e) {
                throw new RuntimeException(e);
            } catch (InvocationTargetException e) {
                throw new IllegalStateException("Could not initialize the configuration class. Please make sure the configuration file contains every required field.", e);
            }
        }
        return configs;
    }
}
