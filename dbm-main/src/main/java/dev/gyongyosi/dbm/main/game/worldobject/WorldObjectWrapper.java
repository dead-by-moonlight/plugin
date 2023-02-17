package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;

import java.util.Map;

public class WorldObjectWrapper implements ComponentWrapper {
    private final WorldObject worldObject;
    private final WorldObjectConfig config;
    private final BlockCoordinate blockCoordinate;
    private final ComponentOwner owner;
    private final Map<String, Object> globalConfigs = new NestedLinkedHashMap();
    private final Map<String, Object> objectConfigs = new NestedLinkedHashMap();


    public WorldObjectWrapper(ComponentOwner componentOwner, WorldObject worldObject, BlockCoordinate blockCoordinate, Map<String, Object> globalConfigs, Map<String, Object> objectConfigs) {
        this.owner = componentOwner;
        this.worldObject = worldObject;
        this.config = componentOwner.getWorldObjectConfigList().stream().filter(c -> worldObject.getClass().getName().equals(c.getClassPath())).findFirst().orElseThrow();
        this.blockCoordinate = blockCoordinate;
        if (globalConfigs != null)
            this.globalConfigs.putAll(globalConfigs);
        if (objectConfigs != null)
            this.objectConfigs.putAll(objectConfigs);
        // Global configs is added after instantiating the WorldObject
        worldObject.setObjectConfiguration(objectConfigs);
    }

    public WorldObject getWorldObject() {
        return worldObject;
    }

    @Override
    public ComponentOwner getOwner() {
        return owner;
    }

    @Override
    public String getId() {
        return config.getConfigName();
    }

    @Override
    public String getDisplayName() {
        return config.getDisplayName();
    }

    @Override
    public String getDescription() {
        return config.getDescription();
    }

    public BlockCoordinate getBlockCoordinate() {
        return blockCoordinate;
    }

    public String getMaterial() {
        return config.getMaterial();
    }

    public Map<String, Object> getGlobalConfigs() {
        NestedLinkedHashMap map = new NestedLinkedHashMap();
        map.putAll(globalConfigs);
        return map;
    }

    public Map<String, Object> getObjectConfigs() {
        NestedLinkedHashMap map = new NestedLinkedHashMap();
        map.putAll(objectConfigs);
        return map;
    }
}
