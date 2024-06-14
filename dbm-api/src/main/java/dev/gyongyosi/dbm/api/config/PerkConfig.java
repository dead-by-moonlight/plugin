package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PerkConfig extends CommonConfig {

    private final List<DbmPlayerTypeEnum> playerTypes;
    private final int totemAmount;
    private final boolean boonPerk;

    public PerkConfig(String configName, Map<String, Object> configMap) {
        super("perks." + configName, configMap);
        playerTypes = ((List<String>) configMap.get("playerTypes")).stream().map(DbmPlayerTypeEnum::valueOf).toList();

        var tAmount = (Integer) configMap.get("totemAmount");
        if (tAmount == null || tAmount < 0)
            this.totemAmount = 0;
        else
            this.totemAmount = tAmount;

        var bPerk = (Boolean) configMap.get("boonPerk");
        this.boonPerk = Objects.requireNonNullElse(bPerk, false);
    }

    @Override
    protected List<Class<?>> getClassSet() {
        return new ArrayList<>(DeadByMoonlightAPI.getPerks());
    }

    public List<DbmPlayerTypeEnum> getPlayerTypes() {
        return playerTypes;
    }

    public int getHexTotemAmount() {
        return totemAmount;
    }

    public boolean isBoonPerk() {
        return boonPerk;
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }
}
