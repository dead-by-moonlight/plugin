package dev.gyongyosi.dbm.api.config;

import java.util.Map;

public class PerkConfig extends CommonConfig {

    public PerkConfig(String configName, Map<String, Object> configMap) {
        super("perks." + configName, configMap);
    }
}
