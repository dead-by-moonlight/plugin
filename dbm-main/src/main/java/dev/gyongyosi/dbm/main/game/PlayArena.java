package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectWrapper;
import dev.gyongyosi.dbm.main.util.GeneratingArena;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class PlayArena implements Arena {
    private final Logger logger;
    private final String arenaName;
    private final String worldName;
    private final Integer minSurvivors;
    private final Integer maxSurvivors;
    private final BlockCoordinate killerSpawnpoint;
    private final List<BlockCoordinate> survivorSpawnpointList = new ArrayList<>();
    private final BlockCoordinate lobbySpawnpoint;
    private final List<WorldObjectWrapper> worldObjectWrapperList;
    private final Map<String, Object> globalConfigs;
    private boolean fairWorldObjectGeneration = true;

    public PlayArena(Logger logger, Map<String, Object> settings, int survivorCount) throws InvalidArenaException {
        isArenaValid(settings);
        this.logger = logger;
        this.arenaName = (String) settings.get("name");
        this.worldName = (String) settings.get("worldname");
        this.minSurvivors = (Integer) settings.get("players.minimumSurvivors");
        this.maxSurvivors = (Integer) settings.get("players.maximumSurvivors");
        this.globalConfigs = (Map<String, Object>)  settings.get("globalConfigs");
        this.lobbySpawnpoint = (BlockCoordinate) settings.get("spawnpoints.lobby");

        List<BlockCoordinate> list = selectSpawnpoints(settings, survivorCount);
        this.killerSpawnpoint = list.remove(list.size()-1);
        this.survivorSpawnpointList.addAll(list);

        GeneratingArena generatingArena = new GeneratingArena();
        generatingArena.setKillerSpawnpoint(this.killerSpawnpoint);
        generatingArena.setSurvivorSpawnpoints(this.survivorSpawnpointList);

        this.worldObjectWrapperList = new ArrayList<>();
        var woMap = selectWorldObjects(settings, generatingArena);
        for (var entry : woMap.entrySet()) {
            for (var record : entry.getValue()) {
                worldObjectWrapperList.add(createWrapper(entry.getKey(), record.getCoordinate(), record.getObjectConfigs()));
            }
        }
    }

    private void isArenaValid(Map<String, Object> settings) throws InvalidArenaException {
        List<String> errorMessages = getArenaCoreErrors(settings);
        errorMessages.addAll(getArenaSpawnAmountErrors(settings));
        errorMessages.addAll(getArenaErrorsForWorldObjects(settings));
        StringBuilder message = new StringBuilder();
        for (String msg : errorMessages) {
            message.append(msg).append("\n");
        }
        if (!errorMessages.isEmpty()) {
            throw new InvalidArenaException(message.substring(0, message.length() - 1));
        }
    }

    private List<String> getArenaCoreErrors(Map<String, Object> settings) {
        List<String> errorMessages = new ArrayList<>();
        Integer minS = (Integer) settings.get("players.minimumSurvivors");
        Integer maxS = (Integer) settings.get("players.maximumSurvivors");
        if (minS == null || maxS == null) {
            errorMessages.add(LanguageManager.getString("core.arenaError.noPlayerSettings", "Minimum and/or maximum amount of Survivors are not set."));
        } else if (minS > maxS) {
            errorMessages.add(LanguageManager.getString("core.arenaError.maximumBiggerThanMinimum", "The minimum amount of Survivors cannot be greater than the maximum amount of Survivors"));
        }

        BlockCoordinate lobby = (BlockCoordinate) settings.get("spawnpoints.lobby");
        if (lobby == null) {
            errorMessages.add(LanguageManager.getString("core.arenaError.noLobby", "There is no lobby spawnpoint set"));
        }

        List<BlockCoordinate> killerSpawnpoints = (List<BlockCoordinate>) settings.get("spawnpoints.killer");
        if (killerSpawnpoints == null || killerSpawnpoints.size() == 0) {
            errorMessages.add(LanguageManager.getString("core.arenaError.noKiller", "There are no killer spawnpoints set"));
        }

        List<BlockCoordinate> survivorSpawnpoints = (List<BlockCoordinate>) settings.get("spawnpoints.survivor");
        if (survivorSpawnpoints == null || maxS == null || survivorSpawnpoints.size() < maxS) {
            errorMessages.add(LanguageManager.getString("core.arenaError.noSurvivors", "There are not enough survivor spawnpoints set"));
        }

        List<BlockCoordinate> leverSpawnpoints = (List<BlockCoordinate>) settings.get("spawnpoints.lever");
        if (leverSpawnpoints == null || leverSpawnpoints.size() < 2) {
            errorMessages.add(LanguageManager.getString("core.arenaError.noLever", "There are not enough (2) exit lever spawnpoints set"));
        }

        List<Position> hookPoints = (List<Position>) settings.get("hooks");
        if (hookPoints == null || hookPoints.size() == 0) {
            errorMessages.add(LanguageManager.getString("core.arenaError.noHooks", "There are no hooks set"));
        }

        return errorMessages;
    }

    private WorldObjectWrapper createWrapper(WorldObjectConfig config, BlockCoordinate coordinate, Map<String, Object> objectConfig) {
        WorldObject wo = createWorldObjectFromConfig(config, (Map<String, Object>) globalConfigs.get(config.getConfigName()));
        if (wo == null) {
            return null;
        }
        ComponentOwner co = DeadByMoonlightAPI.getOwner(wo.getClass()).orElseThrow();
        return new WorldObjectWrapper(co, wo, coordinate, (Map<String, Object>) globalConfigs.get(config.getConfigName()), objectConfig);
    }

    private List<String> getArenaSpawnAmountErrors(Map<String, Object> settings) {
        List<String> errorMessages = new ArrayList<>();
        Map<String, Object> globalWorldObjectConfig = (Map<String, Object>) settings.get("globalConfigs.worldobjects");
        List<String> keys = globalWorldObjectConfig.keySet().stream()
                .filter(s -> {
                    String[] split = s.split("\\.");
                    return split.length == 3 && split[1].equals("spawn") && split[2].equals("amount");
                }).toList();
        for (String key : keys) {
            String wo = key.split("\\.")[0];
            List list = (List) settings.get("worldobjects." + wo);
            int amount = list == null ? 0 : list.size();
            int requiredAmount = (int)globalWorldObjectConfig.get(wo + ".spawn.amount");
            if (amount < requiredAmount) {
                errorMessages.add(LanguageManager.getString("core.arenaError.notEnoughWorldObjects", "There are less spawnpoints set than the required amount for") + " " + wo);
            }
        }
        return errorMessages;
    }

    private List<String> getArenaErrorsForWorldObjects(Map<String, Object> settings) {
        List<String> errorMessages = new ArrayList<>();
        DeadByMoonlightAPI.getWorldObjects().stream()
                .map(DeadByMoonlightAPI::instantiateObject)
                .map(c -> c.getArenaConfigurationErrorList(settings))
                .filter(Objects::nonNull)
                .forEach(errorMessages::addAll);
        return errorMessages;
    }

    private List<BlockCoordinate> selectSpawnpoints(Map<String, Object> settings, int survivorCount) {
        List<BlockCoordinate> selectedSpawnpoints = new ArrayList<>();
        Random rand = new Random();

        List<BlockCoordinate> survivorList = new ArrayList<> ((List<BlockCoordinate>) settings.get("spawnpoints.survivor"));
        while (selectedSpawnpoints.size() < survivorCount) {
            BlockCoordinate selected = survivorList.get(rand.nextInt(survivorList.size()));
            selectedSpawnpoints.add(selected);
            survivorList.remove(selected);
        }

        List<BlockCoordinate> killerList = (List<BlockCoordinate>) settings.get("spawnpoints.killer");
        selectedSpawnpoints.add(killerList.get(rand.nextInt(killerList.size())));

        return selectedSpawnpoints;
    }

    private Map<WorldObjectConfig, Stack<WorldObjectRecord>> selectWorldObjects(Map<String, Object> settings, GeneratingArena generatingArena) {
        Map<WorldObjectConfig, Stack<WorldObjectRecord>> selectedWorldObjects = new HashMap<>();
        Random rand = new Random();

        List<Pair<WorldObjectConfig, List<WorldObjectRecord>>> worldObjectsInConfig = DeadByMoonlightAPI.getWorldObjectConfigs().stream()
                .map(c -> getAllRecords(c, settings))
                .filter(Objects::nonNull)
                .toList();

        worldObjectsInConfig.stream()
                .map(Pair::first)
                .forEach(c -> selectedWorldObjects.put(c, new Stack<>()));

        worldObjectsInConfig.stream()
                .map(Pair::first)
                .forEach(c -> generatingArena.getWorldObjectConfigs().put(c, new Stack<>()));

        List<WorldObject> woList = worldObjectsInConfig.stream()
                .map(Pair::first)
                .map(c -> createWorldObjectFromConfig(c, (Map<String, Object>) globalConfigs.get(c.getConfigName())))
                .filter(Objects::nonNull)
                .toList();

        for (var pair : worldObjectsInConfig) {
            int amount = (int) settings.get("globalConfigs." + pair.first().getConfigName() + ".spawn.amount");

            WorldObject checkerObject = woList.stream()
                    .filter(w -> pair.first().getClassPath().equals(w.getClass().getName()))
                    .findFirst().orElseThrow();
            if (!generateWorldObjects(pair.first(), pair.second(), generatingArena, checkerObject, amount)) {
                fairWorldObjectGeneration = false;
                logger.log(Level.WARNING, "Fair '" + pair.first().getConfigName().split("\\.")[1] + "' placement was not possible. Spawning them totally randomly.");
                generatingArena.getWorldObjectConfigs().get(pair.first()).clear();
                List<WorldObjectRecord> selected = new ArrayList<>();
                List<WorldObjectRecord> remaining = new ArrayList<>(pair.second());
                while (selected.size() < amount) {
                    WorldObjectRecord record = remaining.get(rand.nextInt(remaining.size()));
                    remaining.remove(record);
                    generatingArena.getWorldObjectConfigs().get(pair.first()).add(record);
                    selected.add(record);
                }
                selected.forEach(c -> selectedWorldObjects.get(pair.first()).add(c));
            }
        }

        return generatingArena.getWorldObjectConfigs();
    }

    private boolean generateWorldObjects(WorldObjectConfig config, List<WorldObjectRecord> records, GeneratingArena generatingArena, WorldObject checkerObject, int amount) {
        Stack<WorldObjectRecord> currentRecords = generatingArena.getWorldObjectConfigs().get(config);

        // The required amount of objects is already generated, success
        if (currentRecords.size() >= amount)
            return true;

        // Collect valid records with current selection
        List<WorldObjectRecord> suitableLocations = new ArrayList<>();
        for (WorldObjectRecord worldObjectRecord : records) {
            if (!currentRecords.contains(worldObjectRecord) && checkerObject.canSpawn(generatingArena, worldObjectRecord)) {
                suitableLocations.add(worldObjectRecord);
            }
        }

        // The remaining possible locations are not enough, revert
        if (suitableLocations.size() < amount - currentRecords.size())
            return false;

        List<WorldObjectRecord> triedBadLocations = new ArrayList<>();

        // Choose a random suitable record
        int index = new Random().nextInt(suitableLocations.size());
        currentRecords.push(suitableLocations.get(index));

        boolean result = false;
        while (!result && triedBadLocations.size() != suitableLocations.size()) {
            // Choose a random suitable record next, if there is no suitable record, this will return false.
            result = generateWorldObjects(config, records, generatingArena, checkerObject, amount);
            if (!result) {
                WorldObjectRecord record = currentRecords.pop();
                triedBadLocations.add(record);
                List<WorldObjectRecord> newSuitableLocations = new ArrayList<>(suitableLocations);
                for (WorldObjectRecord r : suitableLocations) {
                    if (triedBadLocations.contains(r))
                        newSuitableLocations.remove(r);
                }
                if (newSuitableLocations.size() > 0) {
                    index = new Random().nextInt(newSuitableLocations.size());
                    currentRecords.push(newSuitableLocations.get(index));
                }
                else
                    return false;
            }
        }
        return result;
    }

    boolean isFairWorldObjectGeneration() {
        return fairWorldObjectGeneration;
    }

    private Pair<WorldObjectConfig, List<WorldObjectRecord>> getAllRecords(WorldObjectConfig config, Map<String, Object> settings) {
        List<WorldObjectRecord> records = (List<WorldObjectRecord>) settings.get(config.getConfigName());
        if (records == null)
            return null;

        return new Pair<>(config, records);
    }

    private WorldObject createWorldObjectFromConfig(WorldObjectConfig config, Map<String, Object> globalConfigs) {
        try {
            WorldObject wo = (WorldObject) DeadByMoonlightAPI.instantiateObject(Class.forName(config.getClassPath()));
            wo.setGlobalConfiguration(globalConfigs);
            return wo;
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "Class not found for path: " + config.getClassPath(), e);
        }
        return null;
    }

    @Override
    public Optional<BlockCoordinate> getLobbyCoordinate() {
        return Optional.ofNullable(lobbySpawnpoint);
    }


    @Override
    public List<BlockCoordinate> getSurvivorSpawnpoints() {
        return new ArrayList<>(survivorSpawnpointList);
    }

    @Override
    public BlockCoordinate getKillerSpawnpoint() {
        return killerSpawnpoint;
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

    public final Map<String, Object> getGlobalConfig(String key) {
        return (Map<String, Object>) globalConfigs.get(key);
    }

    protected List<WorldObjectWrapper> getWorldObjectWrapperList() {
        return new ArrayList<>(worldObjectWrapperList);
    }

    public abstract void placeBlocks();

    public abstract void removeBlocks();
}
