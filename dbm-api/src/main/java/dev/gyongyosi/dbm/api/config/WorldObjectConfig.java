package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class WorldObjectConfig extends CommonConfig {

    public WorldObjectConfig(String configName, Map<String, Object> configMap) {
        super("worldobjects." + configName, configMap);
    }

    @Override
    protected List<Class<?>> getClassSet() {
        return new ArrayList<>(DeadByMoonlightAPI.getWorldObjects());
    }

    public String getMaterial() {
        return configMap.get("material").toString();
    }

    public Optional<Map<String, Object>> getDefaultArenaObjectConfig() {
        return Optional.ofNullable((Map<String, Object>) configMap.get("defaultArenaObjectConfigs"));
    }

    public Map<String, Object> getDefaultArenaGlobalConfig() {
        Map<String, Object> oldMap = (Map<String, Object>) configMap.get("defaultArenaGlobalConfigs");
        if (oldMap == null)
            return new NestedLinkedHashMap();
        Map<String, Object> newMap = new NestedLinkedHashMap();
        oldMap.forEach((k, v) -> newMap.put(getConfigName() + "." + k, v));
        return newMap;
    }
}
