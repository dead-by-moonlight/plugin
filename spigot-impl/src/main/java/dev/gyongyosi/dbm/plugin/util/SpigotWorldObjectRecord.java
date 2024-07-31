package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.helper.spigot.util.SpigotBlockCoordinate;
import dev.gyongyosi.dbm.main.util.WorldObjectRecordImpl;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class SpigotWorldObjectRecord extends WorldObjectRecordImpl implements ConfigurationSerializable, Serializable {

    public SpigotWorldObjectRecord(SpigotBlockCoordinate blockCoordinate, Map<String, Object> settings) {
        super(blockCoordinate, settings);
    }

    public SpigotWorldObjectRecord(Map<String, Object> map) {
        super((SpigotBlockCoordinate) map.get("location"), (Map<String, Object>) map.get("settings"));
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("location", getCoordinate());
        map.put("settings", getObjectConfigs());
        return map;
    }
}
