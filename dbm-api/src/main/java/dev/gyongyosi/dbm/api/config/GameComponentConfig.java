package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameComponentConfig extends CommonConfig {
    public GameComponentConfig(String configName, Map<String, Object> configMap) {
        super("gamecomponents." + configName, configMap);
    }

    @Override
    protected List<Class<?>> getClassSet() {
        return new ArrayList<>(DeadByMoonlightAPI.getGameComponents());
    }
}
