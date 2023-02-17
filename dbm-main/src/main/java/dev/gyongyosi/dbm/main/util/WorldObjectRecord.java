package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.Map;
import java.util.Objects;

public class WorldObjectRecord implements dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord {
    private final BlockCoordinate coordinate;
    private final Map<String, Object> settings;

    public WorldObjectRecord(BlockCoordinate coordinate, Map<String, Object> settings) {
        this.coordinate = coordinate;
        this.settings = settings;
    }

    @Override
    public final BlockCoordinate getCoordinate() {
        return coordinate;
    }

    @Override
    public final Map<String, Object> getObjectConfigs() {
        return settings;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorldObjectRecord that = (WorldObjectRecord) o;
        return coordinate.equals(that.coordinate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coordinate);
    }
}
