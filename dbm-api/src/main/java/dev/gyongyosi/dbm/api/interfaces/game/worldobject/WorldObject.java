package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.GeneratingArena;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface WorldObject {
    Set<Survivor> getSurvivors();
    default void setGlobalConfiguration(Map<String, Object> globalConfiguration) {}
    default void setObjectConfiguration(Map<String, Object> objectConfiguration) {}
    default boolean canSpawn(GeneratingArena generatingArena, WorldObjectRecord selectedRecord) {return true;}
    boolean canInteract(DbmPlayer player);
    void startInteraction(DbmPlayer player);
    default List<String> getArenaConfigurationErrorList(final Map<String, Object> arenaConfiguration) {return null;}
}
