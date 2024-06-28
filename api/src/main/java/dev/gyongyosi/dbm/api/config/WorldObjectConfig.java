package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.util.Map;
import java.util.Optional;

public class WorldObjectConfig extends ComponentConfig {

    public WorldObjectConfig(String configName, Map<String, Object> configMap) {
        super("worldobjects." + configName, configMap);
    }

    @Override
    public Class<? extends ComponentCore> getCoreType() {
        return WorldObjectCore.class;
    }

    @Override
    public ComponentTypeEnum getComponentType() {
        return ComponentTypeEnum.WORLD_OBJECT;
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
