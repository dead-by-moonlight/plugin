package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.util.HashMap;
import java.util.Map;

public class SpigotBlockCoordinate extends BlockCoordinate implements ConfigurationSerializable {


    public SpigotBlockCoordinate(Location location, int faceX, int faceY, int faceZ, String faceAttached) {
        super(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ(), faceX, faceY, faceZ, faceAttached);
    }

    public SpigotBlockCoordinate(Map<String, Object> map) {
        this((Location) map.get("location"), (int) map.get("faceX"), (int) map.get("faceY"), (int) map.get("faceZ"), (String) map.get("faceAttached"));
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        Location location = new Location(Bukkit.getWorld(getWorldName()), getX().intValue(), getY().intValue(), getZ().intValue());
        map.put("location", location);
        map.put("faceX", getFaceX());
        map.put("faceY", getFaceY());
        map.put("faceZ", getFaceZ());
        map.put("faceAttached", getFaceAttached());
        return map;
    }
}
