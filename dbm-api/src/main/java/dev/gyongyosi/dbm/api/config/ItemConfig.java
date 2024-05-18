package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.exception.ConfigException;
import dev.gyongyosi.dbm.api.interfaces.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.util.HashMap;
import java.util.Map;

public class ItemConfig extends CommonConfig {

    private final Map<RarityEnum, Map<String, Object>> values = new HashMap<>();

    public ItemConfig(String configName, Map<String, Object> configMap) {
        super("items." + configName, configMap);
        readValues();
    }

    public Map<String, Object> getConfigForRarity(RarityEnum rarity) {
        var m = new NestedLinkedHashMap();
        m.putAll(values.get(rarity));
        return m;
    }

    private void readValues() {
        var map = (Map<String, Object>)configMap.get("rarity");
        for (var r : RarityEnum.values()) {
            if (!map.containsKey(r.toString())) {
                throw new ConfigException("'" + getConfigName() + "' does not have values for rarity '" + r + "'.");
            }
        }
        var commonMap = new NestedLinkedHashMap();
        commonMap.putAll((Map<String, Object>)map.get(RarityEnum.COMMON.toString()));
        values.put(RarityEnum.COMMON, commonMap);

        for (var r : RarityEnum.values()) {
            if (r == RarityEnum.COMMON)
                continue;
            var rarityMap = (Map<String, Object>)map.get(r.toString());
            if (!commonMap.keySet().containsAll(rarityMap.keySet()) || !rarityMap.keySet().containsAll(commonMap.keySet())) {
                throw new ConfigException("The rarity map of '" + getConfigName() + "' does not have equal keySets.");
            }
            var rMap = new NestedLinkedHashMap();
            rMap.putAll(rarityMap);
            values.put(r, rMap);
        }
    }
}
