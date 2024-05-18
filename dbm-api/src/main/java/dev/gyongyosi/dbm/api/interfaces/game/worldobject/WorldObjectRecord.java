package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.Map;

public interface WorldObjectRecord {
    BlockCoordinate getCoordinate();

    Map<String, Object> getObjectConfigs();
}
