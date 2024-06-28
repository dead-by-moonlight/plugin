package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;

import java.util.List;
import java.util.Map;

public class StatusEffectConfig extends ComponentConfig {
    private final List<DbmPlayerTypeEnum> playerTypes;

    public StatusEffectConfig(String configName, Map<String, Object> configMap) {
        super("statuseffects." + configName, configMap);
        playerTypes = ((List<String>) configMap.get("playerTypes")).stream().map(DbmPlayerTypeEnum::valueOf).toList();
        if (configName.equalsIgnoreCase("notification"))
            throw new IllegalArgumentException("'notification' is not a valid configName.");
    }

    @Override
    public Class<? extends ComponentCore> getCoreType() {
        return StatusEffectCore.class;
    }

    @Override
    public ComponentTypeEnum getComponentType() {
        return ComponentTypeEnum.STATUS_EFFECT;
    }

    public List<DbmPlayerTypeEnum> getPlayerTypes() {
        return playerTypes;
    }
}
