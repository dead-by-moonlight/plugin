package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;
import dev.gyongyosi.dbm.main.util.WorldObjectRecord;

import java.util.*;

public abstract class CreateArena {

    private final Map<String, Object> settings;
    private final String arenaName;
    private final String worldName;
    private final Integer minSurvivors;

    public CreateArena(Map<String, Object> settings) {
        this.settings = settings;
        this.arenaName = (String) settings.get("name");
        this.worldName = (String) settings.get("worldname");
        this.minSurvivors = (Integer) settings.get("minsurvivors");
    }

    public Optional<BlockCoordinate> getLobbyCoordinate() {
        return Optional.ofNullable((BlockCoordinate)settings.get("spawnpoints.lobby"));
    }

    public String getName() {
        return arenaName;
    }

    public String getWorldName() {
        return worldName;
    }

    public List<BlockCoordinate> getKillerSpawnpoints() {
        return getCoordinates("spawnpoints." + SpawnPointTypeEnum.KILLER);
    }

    public List<BlockCoordinate> getSurvivorSpawnpoints() {
        return getCoordinates("spawnpoints." + SpawnPointTypeEnum.SURVIVOR);
    }

    public Map<String, Object> getSettings() {
        return new HashMap<>(settings);
    }

    public void addSpawnpoint(BlockCoordinate coordinate, SpawnPointTypeEnum spawnPointType) {
        if (spawnPointType == SpawnPointTypeEnum.LOBBY) {
            settings.put("spawnpoints.lobby", coordinate);
            return;
        }
        List<BlockCoordinate> coordinates = getCoordinates("spawnpoints." + spawnPointType.toString().toLowerCase());
        coordinates.add(coordinate);
        settings.put("spawnpoints." + spawnPointType.toString().toLowerCase(), coordinates);
    }

    public void removeSpawnpoint(BlockCoordinate coordinate) {
        getCoordinates("spawnpoints." + SpawnPointTypeEnum.SURVIVOR.toString().toLowerCase()).removeIf(c -> c.equals(coordinate));
        getCoordinates("spawnpoints." + SpawnPointTypeEnum.KILLER.toString().toLowerCase()).removeIf(c -> c.equals(coordinate));
        getCoordinates("spawnpoints." + SpawnPointTypeEnum.LOBBY.toString().toLowerCase()).removeIf(c -> c.equals(coordinate));
    }

    private List<BlockCoordinate> getCoordinates(String path) {
        List<BlockCoordinate> coordinates = (List<BlockCoordinate>) settings.get(path.toLowerCase());
        if (coordinates == null)
            return new ArrayList<>();
        return coordinates;
    }

    public void addWorldObject(Position position, Class<? extends WorldObject> worldObjectClass) {
        String key = "worldobjects." + worldObjectClass.getName();
        WorldObjectRecord record = new WorldObjectRecord(worldObjectClass.getName(), null, position);
        addWorldObject(key, record);
    }

    public void addWorldObject(BlockCoordinate blockCoordinate, Class<? extends WorldObject> worldObjectClass) {
        String key = "worldobjects." + worldObjectClass.getName();
        WorldObjectRecord record = new WorldObjectRecord(worldObjectClass.getName(), blockCoordinate, null);
        addWorldObject(key, record);
    }

    private void addWorldObject(String key, WorldObjectRecord record) {
        List<WorldObjectRecord> records = (List<WorldObjectRecord>) settings.get(key);
        if (records == null)
            records = new ArrayList<>();
        records.add(record);
        settings.put(key, records);
    }


    public void removeWorldObject(BlockCoordinate blockCoordinate, Class<? extends WorldObject> worldObjectClass) {
        String key = "worldobjects." + worldObjectClass.getName();
        WorldObjectRecord record = new WorldObjectRecord(worldObjectClass.getName(), blockCoordinate, null);
        removeWorldObject(key, record);
    }

    public void removeWorldObject(Position position, Class<? extends WorldObject> worldObjectClass) {
        String key = "worldobjects." + worldObjectClass.getName();
        WorldObjectRecord record = new WorldObjectRecord(worldObjectClass.getName(), null, position);
        removeWorldObject(key, record);
    }

    private void removeWorldObject(String key, WorldObjectRecord record) {
        List<WorldObjectRecord> records = (List<WorldObjectRecord>) settings.get(key);
        if (records == null)
            return;
        records.remove(record);
        settings.put(key, records);
    }
}
