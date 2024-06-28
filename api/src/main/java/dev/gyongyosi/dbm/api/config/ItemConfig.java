package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.exception.ConfigException;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.util.HashMap;
import java.util.Map;

public class ItemConfig extends ComponentConfig {

    private static final String MINIMUM = "minimum";
    private static final String MAXIMUM = "maximum";

    private final Map<RarityEnum, Map<String, Object>> values = new HashMap<>();

    public ItemConfig(String configName, Map<String, Object> configMap) {
        super("items." + configName, configMap);
        readValues();
    }

    @Override
    public Class<? extends ComponentCore> getCoreType() {
        return ItemCore.class;
    }

    @Override
    public ComponentTypeEnum getComponentType() {
        return ComponentTypeEnum.ITEM;
    }

    public Map<String, Object> getConfigForRarity(RarityEnum rarity) {
        var m = new NestedLinkedHashMap();
        m.putAll(values.get(rarity));
        return m;
    }

    private void readValues() {
        var map = (Map<String, Object>) configMap.get("rarity");
        for (var r : RarityEnum.values()) {
            if (!map.containsKey(r.toString())) {
                throw new ConfigException("'" + getConfigName() + "' does not have values for rarity '" + r + "'.");
            }
        }
        var commonMap = new NestedLinkedHashMap();
        commonMap.putAll((Map<String, Object>) map.get(RarityEnum.COMMON.toString()));
        if (!commonMap.containsKey("durability") && !commonMap.containsKey("maximum.durability"))
            throw new ConfigException("'" + getConfigName() + "' does not have durability value(s).");
        values.put(RarityEnum.COMMON, commonMap);


        for (var r : RarityEnum.values()) {
            if (r == RarityEnum.COMMON)
                continue;
            var rarityMap = (Map<String, Object>) map.get(r.toString());
            values.put(r, getRarityMap(commonMap, rarityMap));
        }
    }

    private NestedLinkedHashMap getRarityMap(Map<String, Object> commonMap, Map<String, Object> rarityMap) {

        if (!commonMap.keySet().containsAll(rarityMap.keySet()) || !rarityMap.keySet().containsAll(commonMap.keySet())) {
            throw new ConfigException("The rarity map of '" + getConfigName() + "' does not have equal keySets.");
        }

        if ((rarityMap.containsKey(MINIMUM) && !rarityMap.containsKey(MAXIMUM)) ||
                (rarityMap.containsKey(MAXIMUM) && !rarityMap.containsKey(MINIMUM))) {
            throw new ConfigException("The rarity map of '" + getConfigName() + "' does not have both minimum and maximum keys.");
        }

        if (rarityMap.containsKey(MINIMUM)) {
            var minMap = (Map<String, Object>) rarityMap.get(MINIMUM);
            var maxMap = (Map<String, Object>) rarityMap.get(MAXIMUM);
            if (!minMap.keySet().containsAll(maxMap.keySet()) || !maxMap.keySet().containsAll(minMap.keySet())) {
                throw new ConfigException("The minimum and maximum map of '" + getConfigName() + "' does not have equal keySets.");
            }
        }

        var rMap = new NestedLinkedHashMap();
        rMap.putAll(rarityMap);
        return rMap;
    }
}
