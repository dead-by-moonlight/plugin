package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;
import dev.gyongyosi.dbm.main.util.VariableHelper;

import java.util.*;

public class CreateArena {

    protected final Map<String, Object> settings;
    private final String arenaName;
    private final String worldName;

    public CreateArena(Map<String, Object> settings) {
        this.settings = settings;
        this.arenaName = (String) settings.get("name");
        this.worldName = (String) settings.get("worldname");
        Integer minS = (Integer) settings.get("players.minimumSurvivors");
        settings.put("players.minimumSurvivors", minS != null ? minS : 4);
        Integer maxS = (Integer) settings.get("players.maximumSurvivors");
        settings.put("players.maximumSurvivors", maxS != null ? maxS : 4);
        this.settings.computeIfAbsent("globalConfigs", k -> new NestedLinkedHashMap());
        updateGlobalConfigs();
    }

    private void updateGlobalConfigs() {
        Map<String, Object> map = ((Map<String, Object>)settings.get("globalConfigs"));
        DeadByMoonlightAPI.getWorldObjectConfigs().forEach(
                c -> c.getDefaultArenaGlobalConfig().forEach(
                        (k,v) -> {
                            if (!map.containsKey(k)) {
                                map.put(k, v);
                            }
                        }
                )
        );

        DeadByMoonlightAPI.getGameComponentConfigs().forEach(
                c -> {
                    if (!map.containsKey(c.getConfigName() + ".enabled"))
                        map.put(c.getConfigName() + ".enabled", true);
                }
        );

        DeadByMoonlightAPI.getPerkConfigs().forEach(
                c -> {
                    if (!map.containsKey(c.getConfigName() + ".enabled"))
                        map.put(c.getConfigName() + ".enabled", true);
                }
        );

        DeadByMoonlightAPI.getItemConfigs().forEach(
                c -> {
                    if (!map.containsKey(c.getConfigName() + ".enabled"))
                        map.put(c.getConfigName() + ".enabled", true);
                }
        );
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

    public List<BlockCoordinate> getExitLevers() {
        return getCoordinates("spawnpoints." + SpawnPointTypeEnum.LEVER);
    }

    public List<Position> getHookPositions() {
        return getPositions("hooks");
    }

    public Map<String, Object> getSettings() {
        return new HashMap<>(settings);
    }

    public boolean addSpawnpoint(BlockCoordinate coordinate, SpawnPointTypeEnum spawnPointType) {
        if (spawnPointType == SpawnPointTypeEnum.LOBBY) {
            settings.put("spawnpoints.lobby", coordinate);
            return true;
        }
        List<BlockCoordinate> coordinates = getCoordinates("spawnpoints." + spawnPointType.toString().toLowerCase());
        if (coordinates.contains(coordinate))
            return false;
        coordinates.add(coordinate);
        settings.put("spawnpoints." + spawnPointType.toString().toLowerCase(), coordinates);
        return true;
    }

    public boolean removeSpawnpoint(BlockCoordinate coordinate) {
        if (getCoordinates("spawnpoints." + SpawnPointTypeEnum.SURVIVOR.toString().toLowerCase()).removeIf(c -> c.equals(coordinate))) {
            return true;
        }
        if (getCoordinates("spawnpoints." + SpawnPointTypeEnum.KILLER.toString().toLowerCase()).removeIf(c -> c.equals(coordinate))) {
            return true;
        }
        if (coordinate.equals(getCoordinate("spawnpoints." + SpawnPointTypeEnum.LOBBY.toString().toLowerCase()))) {
            settings.remove("spawnpoints." + SpawnPointTypeEnum.LOBBY.toString().toLowerCase());
            return true;
        }
        return getCoordinates("spawnpoints." + SpawnPointTypeEnum.LEVER.toString().toLowerCase()).removeIf(c -> c.getX() == coordinate.getX() && c.getY() == coordinate.getY() && c.getZ() == coordinate.getZ());
    }

    private List<BlockCoordinate> getCoordinates(String path) {
        List<BlockCoordinate> coordinates = (List<BlockCoordinate>) settings.get(path.toLowerCase());
        if (coordinates == null)
            return new ArrayList<>();
        return coordinates;
    }

    private BlockCoordinate getCoordinate(String path) {
        return (BlockCoordinate) settings.get(path.toLowerCase());
    }

    private List<Position> getPositions(String path) {
        List<Position> positions = (List<Position>) settings.get(path.toLowerCase());
        if (positions == null)
            return new ArrayList<>();
        return positions;
    }

    public boolean addHook(Position position) {
        List<Position> hooks = getPositions("hooks");
        if (hooks.contains(position))
            return false;

        if (position.getYaw() == 0)
            position = new Position(position.getWorldName(), position.getX().doubleValue(), position.getY().doubleValue(), position.getZ().doubleValue(), 0.01, position.getPitch()); // To not get handled as a BlockCoordinate

        hooks.add(position);
        settings.put("hooks", hooks);
        return true;
    }

    public boolean removeHook(Position position) {
        List<Position> hooks = getPositions("hooks");
        Optional<Position> pos = hooks.stream().filter(p -> (int)Math.floor(p.getX().doubleValue()) == (int)Math.floor(position.getX().doubleValue()) &&
                (int)Math.floor(p.getY().doubleValue()) == (int)Math.floor(position.getY().doubleValue()) &&
                (int)Math.floor(p.getZ().doubleValue()) == (int)Math.floor(position.getZ().doubleValue())).findFirst();
        if (pos.isPresent()) {
            hooks.remove(pos.get());
            settings.put("hooks", hooks);
            return true;
        }
        return false;
    }

    public void setSetting(String path, Object value) {
        settings.put(path, value);
    }


    public boolean setGlobalConfig(String key, String value) {
        Map<String, Object> map = ((Map<String, Object>)settings.get("globalConfigs"));
        if (map.containsKey(key)) {
            map.put(key, VariableHelper.convertVariableValue(value));
            return true;
        }
        return false;
    }
}
