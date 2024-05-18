package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.util.Map;
import java.util.Objects;

public class WorldObjectRecordImpl implements WorldObjectRecord {
    private final BlockCoordinate coordinate;
    protected final Map<String, Object> settings;

    public WorldObjectRecordImpl(BlockCoordinate coordinate, Map<String, Object> settings) {
        this.coordinate = coordinate;
        if (settings == null)
            settings = new NestedLinkedHashMap();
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
        WorldObjectRecordImpl that = (WorldObjectRecordImpl) o;
        return coordinate.equals(that.coordinate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coordinate);
    }
}
