package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class WorldObjectWrapper implements ComponentWrapper {
    private final WorldObject worldObject;
    private final WorldObjectConfig config;
    private final BlockCoordinate blockCoordinate;
    private ComponentOwner owner;


    public WorldObjectWrapper(ComponentOwner componentOwner, WorldObject worldObject, BlockCoordinate blockCoordinate) {
        this.owner = componentOwner;
        this.worldObject = worldObject;
        this.config = componentOwner.getWorldObjectConfigList().stream().filter(c -> worldObject.getClass().getName().equals(c.getClassPath())).findFirst().orElseThrow();
        this.blockCoordinate = blockCoordinate;
        worldObject.setConfiguration(config);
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
        return config.getClassPath();
    }

    @Override
    public String getDisplayName() {
        return config.getDisplayName();
    }

    @Override
    public String getDescription() {
        return config.getDescription();
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }

    public BlockCoordinate getBlockCoordinate() {
        return blockCoordinate;
    }
}
