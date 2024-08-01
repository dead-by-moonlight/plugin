package dev.gyongyosi.dbm.spigot.util;

import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.util.WorldObjectRecordImpl;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class SpigotWorldObjectRecord extends WorldObjectRecordImpl implements ConfigurationSerializable, Serializable {

    public SpigotWorldObjectRecord(BlockCoordinate blockCoordinate, Map<String, Object> settings) {
        super(blockCoordinate, settings);
    }

    public SpigotWorldObjectRecord(Map<String, Object> map) {
        super((BlockCoordinate) map.get("location"), (Map<String, Object>) map.get("settings"));
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("location", getCoordinate());
        map.put("settings", getObjectConfigs());
        return map;
    }
}
