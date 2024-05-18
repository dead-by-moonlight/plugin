package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;

import java.util.List;
import java.util.Map;

public class PerkConfig extends CommonConfig {

    private final List<DbmPlayerTypeEnum> playerTypes;

    public PerkConfig(String configName, Map<String, Object> configMap) {
        super("perks." + configName, configMap);
        playerTypes = (List<DbmPlayerTypeEnum>) configMap.get("playerTypes");
    }


    public List<DbmPlayerTypeEnum> getPlayerTypes() {
        return playerTypes;
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }
}
