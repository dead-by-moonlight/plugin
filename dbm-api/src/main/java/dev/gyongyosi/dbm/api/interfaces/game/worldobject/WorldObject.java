package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;

import java.util.Map;
import java.util.Set;

public interface WorldObject {
    Set<Survivor> getSurvivors();
    void setArenaConfiguration(Map<String, Object> configuration);
    void setConfiguration(WorldObjectConfig worldObjectConfig);
}
