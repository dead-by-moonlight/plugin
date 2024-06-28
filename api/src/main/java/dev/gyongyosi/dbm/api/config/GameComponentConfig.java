package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;

import java.util.Map;

public class GameComponentConfig extends ComponentConfig {
    public GameComponentConfig(String configName, Map<String, Object> configMap) {
        super("gamecomponents." + configName, configMap);
    }

    @Override
    public Class<? extends ComponentCore> getCoreType() {
        return GameComponentCore.class;
    }

    @Override
    public ComponentTypeEnum getComponentType() {
        return ComponentTypeEnum.GAME_COMPONENT;
    }
}
