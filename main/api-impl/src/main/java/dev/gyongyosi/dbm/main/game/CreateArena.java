package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;
import dev.gyongyosi.dbm.main.util.VariableHelper;

import java.util.*;

public class CreateArena {

    protected final Map<String, Object> settings;
    private final String arenaName;
    private final String worldName;

    private static final String SPAWNPOINTS = "spawnpoints.";
    private static final String GLOBAL_CONFIGS = "globalConfigs";
    private static final String ENABLED = ".enabled";
    private static final String HOOKS = "hooks";

    public CreateArena(Map<String, Object> settings) {
        this.settings = settings;
        this.arenaName = (String) settings.get("name");
        this.worldName = (String) settings.get("worldname");
        Integer minS = (Integer) settings.get("players.minimumSurvivors");
        settings.put("players.minimumSurvivors", minS != null ? minS : 4);
        Integer maxS = (Integer) settings.get("players.maximumSurvivors");
        settings.put("players.maximumSurvivors", maxS != null ? maxS : 4);
        this.settings.computeIfAbsent(GLOBAL_CONFIGS, k -> new NestedLinkedHashMap());
        updateGlobalConfigs();
    }

    private void updateGlobalConfigs() {
        Map<String, Object> map = ((Map<String, Object>) settings.get(GLOBAL_CONFIGS));
        DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class).forEach(
                c -> c.getDefaultArenaGlobalConfig().forEach(
                        (k, v) -> {
                            if (!map.containsKey(k)) {
                                map.put(k, v);
                            }
                        }
                )
        );

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(GameComponentConfig.class).forEach(
                c -> {
                    if (!map.containsKey(c.getConfigName() + ENABLED))
                        map.put(c.getConfigName() + ENABLED, true);
                }
        );

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(PerkConfig.class).forEach(
                c -> {
                    if (!map.containsKey(c.getConfigName() + ENABLED))
                        map.put(c.getConfigName() + ENABLED, true);
                }
        );

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(ItemConfig.class).forEach(
                c -> {
                    if (!map.containsKey(c.getConfigName() + ENABLED))
                        map.put(c.getConfigName() + ENABLED, true);
                }
        );
    }

    public Optional<BlockCoordinate> getLobbyCoordinate() {
        return Optional.ofNullable((BlockCoordinate) settings.get("spawnpoints.lobby"));
    }

    public String getName() {
        return arenaName;
    }

    public String getWorldName() {
        return worldName;
    }

    public List<BlockCoordinate> getKillerSpawnpoints() {
        return getCoordinates(SPAWNPOINTS + SpawnPointTypeEnum.KILLER);
    }

    public List<BlockCoordinate> getSurvivorSpawnpoints() {
        return getCoordinates(SPAWNPOINTS + SpawnPointTypeEnum.SURVIVOR);
    }

    public List<BlockCoordinate> getExitLevers() {
        return getCoordinates(SPAWNPOINTS + SpawnPointTypeEnum.LEVER);
    }

    public List<Position> getHookPositions() {
        return getPositions(HOOKS);
    }

    public Map<String, Object> getSettings() {
        return new HashMap<>(settings);
    }

    public boolean addSpawnpoint(BlockCoordinate coordinate, SpawnPointTypeEnum spawnPointType) {
        if (spawnPointType == SpawnPointTypeEnum.LOBBY) {
            settings.put("spawnpoints.lobby", coordinate);
            return true;
        }
        List<BlockCoordinate> coordinates = getCoordinates(SPAWNPOINTS + spawnPointType.toString().toLowerCase());
        if (coordinates.contains(coordinate))
            return false;
        coordinates.add(coordinate);
        settings.put(SPAWNPOINTS + spawnPointType.toString().toLowerCase(), coordinates);
        return true;
    }

    public boolean removeSpawnpoint(BlockCoordinate coordinate) {
        if (getCoordinates(SPAWNPOINTS + SpawnPointTypeEnum.SURVIVOR.toString().toLowerCase()).removeIf(c -> c.equals(coordinate))) {
            return true;
        }
        if (getCoordinates(SPAWNPOINTS + SpawnPointTypeEnum.KILLER.toString().toLowerCase()).removeIf(c -> c.equals(coordinate))) {
            return true;
        }
        if (coordinate.equals(getCoordinate(SPAWNPOINTS + SpawnPointTypeEnum.LOBBY.toString().toLowerCase()))) {
            settings.remove(SPAWNPOINTS + SpawnPointTypeEnum.LOBBY.toString().toLowerCase());
            return true;
        }
        return getCoordinates(SPAWNPOINTS + SpawnPointTypeEnum.LEVER.toString().toLowerCase()).removeIf(c -> Objects.equals(c.getX(), coordinate.getX()) && Objects.equals(c.getY(), coordinate.getY()) && Objects.equals(c.getZ(), coordinate.getZ()));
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
        List<Position> hooks = getPositions(HOOKS);
        if (hooks.contains(position))
            return false;

        if (position.getYaw() == 0)
            position = new Position(position.getWorldName(), position.getX().doubleValue(), position.getY().doubleValue(), position.getZ().doubleValue(), 0.01, position.getPitch()); // To not get handled as a BlockCoordinate

        hooks.add(position);
        settings.put(HOOKS, hooks);
        return true;
    }

    public boolean removeHook(Position position) {
        List<Position> hooks = getPositions(HOOKS);
        Optional<Position> pos = hooks.stream().filter(p -> (int) Math.floor(p.getX().doubleValue()) == (int) Math.floor(position.getX().doubleValue()) &&
                (int) Math.floor(p.getY().doubleValue()) == (int) Math.floor(position.getY().doubleValue()) &&
                (int) Math.floor(p.getZ().doubleValue()) == (int) Math.floor(position.getZ().doubleValue())).findFirst();
        if (pos.isPresent()) {
            hooks.remove(pos.get());
            settings.put(HOOKS, hooks);
            return true;
        }
        return false;
    }

    public void setSetting(String path, Object value) {
        settings.put(path, value);
    }


    public boolean setGlobalConfig(String key, String value) {
        Map<String, Object> map = ((Map<String, Object>) settings.get(GLOBAL_CONFIGS));
        if (map.containsKey(key)) {
            map.put(key, VariableHelper.convertVariableValue(value));
            return true;
        }
        return false;
    }
}
