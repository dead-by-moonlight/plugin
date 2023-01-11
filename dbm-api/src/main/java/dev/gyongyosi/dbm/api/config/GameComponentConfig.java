package dev.gyongyosi.dbm.api.config;

import java.util.Map;

public class GameComponentConfig extends CommonConfig {
    public GameComponentConfig(String configName, Map<String, Object> configMap) {
        super("gamecomponents." + configName, configMap);
    }
}
