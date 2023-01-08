package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectWrapper;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class PlayArena implements Arena {

    private final String arenaName;
    private final String worldName;
    private final Integer minSurvivors;
    private final Integer maxSurvivors;
    private final List<BlockCoordinate> killerSpawnpointList;
    private final List<BlockCoordinate> survivorSpawnpointList;
    private final List<WorldObjectWrapper> worldObjectWrapperList = new ArrayList<>();

    public PlayArena(Map<String, Object> settings) {
        this.arenaName = (String) settings.get("name");
        this.worldName = (String) settings.get("worldname");
        this.minSurvivors = (Integer) settings.get("minsurvivors");
        Integer maxS = settings.get("maxsurvivors") == null ? null : (Integer) settings.get("maxsurvivors");
        if (maxS != null && maxS < minSurvivors)
            throw new IllegalStateException("Maximum amount of Survivors cannot be less than the minimum amount of Survivors.");
        maxSurvivors = maxS;
        killerSpawnpointList = getCoordinates(settings, "spawnpoints." + SpawnPointTypeEnum.KILLER);
        survivorSpawnpointList = getCoordinates(settings, "spawnpoints." + SpawnPointTypeEnum.SURVIVOR);

    }

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public String errorMessage() {
        return null;
    }

    @Override
    public Optional<BlockCoordinate> getLobbyCoordinate() {
        return Optional.empty();
    }


    @Override
    public List<BlockCoordinate> getSurvivorSpawnpoints() {
        return new ArrayList<>(survivorSpawnpointList);
    }

    @Override
    public List<BlockCoordinate> getKillerSpawnpoints() {
        return new ArrayList<>(killerSpawnpointList);
    }

    @Override
    public int getMinimumSurvivorAmount() {
        return minSurvivors;
    }

    @Override
    public int getMaximumSurvivorAmount() {
        if (maxSurvivors != null)
            return maxSurvivors;
        return getSurvivorSpawnpoints().size();
    }

    @Override
    public Optional<WorldObject> getWorldObject(BlockCoordinate coordinate) {
        for (WorldObjectWrapper w : worldObjectWrapperList) {
            if (w.getBlockCoordinate().equals(coordinate)) {
                return Optional.of(w.getWorldObject());
            }
        }
        return Optional.empty();
    }

    @Override
    public String getName() {
        return arenaName;
    }

    @Override
    public String getWorldName() {
        return worldName;
    }

    @Override
    public Object getArenaSetting(String path) {
        return null;
    }

    private List<BlockCoordinate> getCoordinates(Map<String, Object> settings, String path) {
        List<BlockCoordinate> coordinates = (List<BlockCoordinate>) settings.get(path);
        if (coordinates == null)
            return new ArrayList<>();
        return coordinates;
    }
}
