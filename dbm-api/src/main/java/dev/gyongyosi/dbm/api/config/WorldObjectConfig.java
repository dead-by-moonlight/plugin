package dev.gyongyosi.dbm.api.config;

import java.util.Map;

public class WorldObjectConfig extends CommonConfig {


    public WorldObjectConfig(String configName, Map<String, Object> configMap) {
        super(configName, configMap);
    }

    public String getMaterial() {
        return configMap.get("material").toString();
    }
    public String getCreatorItemStack() {
        return configMap.get("creatorItemStack").toString();
    }
}
