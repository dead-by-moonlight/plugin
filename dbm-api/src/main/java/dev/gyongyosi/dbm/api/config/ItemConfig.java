package dev.gyongyosi.dbm.api.config;

import java.util.Map;

public class ItemConfig extends CommonConfig {
    public ItemConfig(String configName, Map<String, Object> configMap) {
        super("items." + configName, configMap);
    }
}
