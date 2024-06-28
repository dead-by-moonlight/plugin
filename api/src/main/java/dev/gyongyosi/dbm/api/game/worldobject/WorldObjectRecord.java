package dev.gyongyosi.dbm.api.game.worldobject;

import dev.gyongyosi.dbm.api.location.BlockCoordinate;

import java.util.Map;

public interface WorldObjectRecord {
    BlockCoordinate getCoordinate();

    Map<String, Object> getObjectConfigs();
}
