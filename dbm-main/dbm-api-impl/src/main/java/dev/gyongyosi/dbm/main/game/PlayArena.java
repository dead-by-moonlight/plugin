package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Interactable;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.ComponentTypeEnum;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;
import dev.gyongyosi.dbm.main.util.ComponentInjector;
import dev.gyongyosi.dbm.main.util.GeneratingArenaImpl;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class PlayArena implements Arena {
    //piggy was here:)))))))
    private final Logger logger;
    private final String arenaName;
    private final String worldName;
    private final Integer minSurvivors;
    private final Integer maxSurvivors;
    private final BlockCoordinate killerSpawnpoint;
    private final List<BlockCoordinate> survivorSpawnpointList = new ArrayList<>();
    private final List<ExitGateImpl> exitGateImplList = new ArrayList<>();
    private final BlockCoordinate lobbySpawnpoint;
    private final List<WorldObjectImpl<WorldObjectCore>> worldObjectImplList;
    private final List<Hook> hookList = new ArrayList<>();
    private final Map<String, Object> globalConfigs;
    private boolean fairWorldObjectGeneration = true;
    private final Random r = new Random();

    protected PlayArena(Logger logger, Map<String, Object> settings, int survivorCount, List<ExitGateImpl> exitGateImplList) throws InvalidArenaException {
        isArenaValid(settings);
        this.logger = logger;
        this.arenaName = (String) settings.get("name");
        this.worldName = (String) settings.get("worldname");
        this.minSurvivors = (Integer) settings.get("players.minimumSurvivors");
        this.maxSurvivors = (Integer) settings.get("players.maximumSurvivors");
        this.globalConfigs = (Map<String, Object>) settings.get("globalConfigs");
        this.lobbySpawnpoint = (BlockCoordinate) settings.get("spawnpoints.lobby");
        ((List<Position>) settings.get("hooks")).stream().map(HookImpl::new).forEach(hookList::add);

        this.killerSpawnpoint = selectKillerSpawnpoint(settings);
        this.survivorSpawnpointList.addAll(selectSurvivorSpawnpoints(settings, survivorCount));
        this.exitGateImplList.addAll(exitGateImplList);

        GeneratingArenaImpl generatingArenaImpl = new GeneratingArenaImpl();
        generatingArenaImpl.setKillerSpawnpoint(this.killerSpawnpoint);
        generatingArenaImpl.setSurvivorSpawnpoints(this.survivorSpawnpointList);

        this.worldObjectImplList = new ArrayList<>();
        var woMap = selectWorldObjects(settings, generatingArenaImpl);
        for (var entry : woMap.entrySet()) {
            for (var rec : entry.getValue()) {
                worldObjectImplList.add(createWorldObject(entry.getKey(), rec.getCoordinate(), rec.getObjectConfigs()));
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
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOPLAYERSETTINGS));
        } else if (minS > maxS) {
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_MAXIMUMBIGGERTHANMINIMUM));
        }

        BlockCoordinate lobby = (BlockCoordinate) settings.get("spawnpoints.lobby");
        if (lobby == null) {
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOLOBBY));
        }

        List<BlockCoordinate> killerSpawnpoints = (List<BlockCoordinate>) settings.get("spawnpoints.killer");
        if (killerSpawnpoints == null || killerSpawnpoints.isEmpty()) {
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOKILLER));
        }

        List<BlockCoordinate> survivorSpawnpoints = (List<BlockCoordinate>) settings.get("spawnpoints.survivor");
        if (survivorSpawnpoints == null || maxS == null || survivorSpawnpoints.size() < maxS) {
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOSURVIVORS));
        }

        List<BlockCoordinate> leverSpawnpoints = (List<BlockCoordinate>) settings.get("spawnpoints.lever");
        if (leverSpawnpoints == null || leverSpawnpoints.size() < 2) {
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOLEVER));
        }

        List<Position> hookPoints = (List<Position>) settings.get("hooks");
        if (hookPoints == null || hookPoints.isEmpty()) {
            errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOHOOKS));
        }

        return errorMessages;
    }

    private WorldObjectImpl<WorldObjectCore> createWorldObject(WorldObjectConfig config, BlockCoordinate coordinate, Map<String, Object> objectConfig) {
        WorldObjectCore wo = createWorldObjectFromConfig(config);
        if (wo == null) {
            return null;
        }
        ComponentOwner co = DeadByMoonlightAPI.getOwner(wo.getClass()).orElseThrow();
        return new WorldObjectImpl<>(co, config, wo, coordinate, (Map<String, Object>) globalConfigs.get(config.getConfigName()), objectConfig);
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
            int requiredAmount = (int) globalWorldObjectConfig.get(wo + ".spawn.amount");
            if (amount < requiredAmount) {
                errorMessages.add(LanguageManager.getString(LanguageTextEnum.ARENAERROR_NOTENOUGHWORLDOBJECTS, wo));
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

    private List<BlockCoordinate> selectSurvivorSpawnpoints(Map<String, Object> settings, int survivorCount) {
        List<BlockCoordinate> selectedSpawnpoints = new ArrayList<>();

        List<BlockCoordinate> survivorList = new ArrayList<>((List<BlockCoordinate>) settings.get("spawnpoints.survivor"));
        while (selectedSpawnpoints.size() < survivorCount) {
            BlockCoordinate selected = survivorList.get(r.nextInt(survivorList.size()));
            selectedSpawnpoints.add(selected);
            survivorList.remove(selected);
        }

        return selectedSpawnpoints;
    }

    private BlockCoordinate selectKillerSpawnpoint(Map<String, Object> settings) {
        List<BlockCoordinate> killerList = (List<BlockCoordinate>) settings.get("spawnpoints.killer");
        return killerList.get(r.nextInt(killerList.size()));
    }

    private Map<WorldObjectConfig, Stack<WorldObjectRecord>> selectWorldObjects(Map<String, Object> settings, GeneratingArenaImpl generatingArenaImpl) {
        Map<WorldObjectConfig, Stack<WorldObjectRecord>> selectedWorldObjects = new HashMap<>();

        List<Pair<WorldObjectConfig, List<WorldObjectRecord>>> worldObjectsInConfig = DeadByMoonlightAPI.getWorldObjectConfigs().stream()
                .map(c -> getAllRecords(c, settings))
                .filter(Objects::nonNull)
                .toList();

        worldObjectsInConfig.stream()
                .map(Pair::first)
                .forEach(c -> selectedWorldObjects.put(c, new Stack<>()));

        worldObjectsInConfig.stream()
                .map(Pair::first)
                .forEach(c -> generatingArenaImpl.getWorldObjectConfigs().put(c, new Stack<>()));

        for (var pair : worldObjectsInConfig) {
            WorldObjectConfig config = pair.first();
            int amount = (int) settings.get("globalConfigs." + pair.first().getConfigName() + ".spawn.amount");
            WorldObjectImpl<?> checkerObject = createWorldObject(config, null, null);
            assert checkerObject != null;
            ComponentInjector.injectComponent(ComponentTypeEnum.WORLD_OBJECT, checkerObject.getCore(), null, null, null, checkerObject, DeadByMoonlightAPI.getOwner(checkerObject.getCore().getClass()).map(ComponentOwner::getLogger).orElseThrow());
            if (!generateWorldObjects(pair.first(), pair.second(), generatingArenaImpl, checkerObject.getCore(), amount)) {
                fairWorldObjectGeneration = false;
                logger.log(Level.WARNING, "[" + arenaName + "]: Fair '" + pair.first().getConfigName().split("\\.")[1] + "' placement was not possible. Spawning them totally randomly.");
                generatingArenaImpl.getWorldObjectConfigs().get(pair.first()).clear();
                List<WorldObjectRecord> selected = new ArrayList<>();
                List<WorldObjectRecord> remaining = new ArrayList<>(pair.second());
                while (selected.size() < amount) {
                    WorldObjectRecord record = remaining.get(r.nextInt(remaining.size()));
                    remaining.remove(record);
                    generatingArenaImpl.getWorldObjectConfigs().get(pair.first()).add(record);
                    selected.add(record);
                }
                selected.forEach(c -> selectedWorldObjects.get(pair.first()).add(c));
            }
        }

        return generatingArenaImpl.getWorldObjectConfigs();
    }

    private boolean generateWorldObjects(WorldObjectConfig config, List<WorldObjectRecord> records, GeneratingArenaImpl generatingArenaImpl, WorldObjectCore checkerObject, int amount) {
        Stack<WorldObjectRecord> currentRecords = generatingArenaImpl.getWorldObjectConfigs().get(config);

        // The required amount of objects is already generated, success
        if (currentRecords.size() >= amount)
            return true;

        // Collect valid records with current selection
        List<WorldObjectRecord> suitableLocations = new ArrayList<>();
        for (WorldObjectRecord worldObjectRecord : records) {
            if (!currentRecords.contains(worldObjectRecord) && checkerObject.canSpawn(generatingArenaImpl, worldObjectRecord)) {
                suitableLocations.add(worldObjectRecord);
            }
        }

        // The remaining possible locations are not enough, revert
        if (suitableLocations.size() < amount - currentRecords.size())
            return false;

        List<WorldObjectRecord> triedBadLocations = new ArrayList<>();

        // Choose a random suitable record
        int index = r.nextInt(suitableLocations.size());
        currentRecords.push(suitableLocations.get(index));

        boolean result = false;
        while (!result && triedBadLocations.size() != suitableLocations.size()) {
            // Choose a random suitable record next, if there is no suitable record, this will return false.
            result = generateWorldObjects(config, records, generatingArenaImpl, checkerObject, amount);
            if (!result) {
                WorldObjectRecord worldObjectRecord = currentRecords.pop();
                triedBadLocations.add(worldObjectRecord);
                List<WorldObjectRecord> newSuitableLocations = new ArrayList<>(suitableLocations);
                for (WorldObjectRecord rec : suitableLocations) {
                    if (triedBadLocations.contains(rec))
                        newSuitableLocations.remove(rec);
                }
                if (!newSuitableLocations.isEmpty()) {
                    index = r.nextInt(newSuitableLocations.size());
                    currentRecords.push(newSuitableLocations.get(index));
                } else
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

    private WorldObjectCore createWorldObjectFromConfig(WorldObjectConfig config) {
        try {
            return (WorldObjectCore) DeadByMoonlightAPI.instantiateObject(Class.forName(config.getClassPath()));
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
    public List<BlockCoordinate> getSurvivorSpawnpointList() {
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
        return getSurvivorSpawnpointList().size();
    }

    @Override
    public List<dev.gyongyosi.dbm.api.interfaces.game.ExitGate> getExitGateList() {
        return new ArrayList<>(exitGateImplList);
    }

    @Override
    public List<dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject<WorldObjectCore>> getWorldObjectList() {
        return new ArrayList<>(worldObjectImplList);
    }

    @Override
    public <T extends WorldObjectCore> Optional<dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject<T>> getWorldObject(BlockCoordinate coordinate, Class<T> type) {
        for (WorldObjectImpl<?> w : worldObjectImplList) {
            if (w.getBlockCoordinate().equals(coordinate) && w.getCore().getClass().isAssignableFrom(type)) {
                return Optional.of((dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject<T>) w);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Interactable> getInteractable(BlockCoordinate coordinate) {
        for (WorldObjectImpl<?> w : worldObjectImplList) {
            if (w.getBlockCoordinate().equals(coordinate))
                return Optional.of(w);
        }
        for (var gate : exitGateImplList) {
            if (gate.getLever().equals(coordinate))
                return Optional.of(gate);
        }
        return Optional.empty();
    }

    // TODO Optimize using hashmaps
    @Override
    public <T extends WorldObjectCore> List<WorldObject<T>> getWorldObjectsOfType(Class<T> type) {
        return worldObjectImplList.stream()
                .filter(w -> type.isAssignableFrom(w.getCore().getClass()))
                .map(w -> (dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject<T>) w)
                .toList();

    }

    @Override
    public List<Hook> getHookList() {
        return new ArrayList<>(hookList);
    }

    @Override
    public List<Hook> getAvailableHooks(Position p) {
        return hookList.stream()
                .filter(Hook::isFree)
                .filter(h -> Math.abs(h.getPlayerPosition().getX().doubleValue() - p.getX().doubleValue()) <= 0.7
                        && Math.abs(h.getPlayerPosition().getY().intValue() - p.getY().doubleValue()) <= 2
                        && Math.abs(h.getPlayerPosition().getZ().doubleValue() - p.getZ().doubleValue()) <= 0.7)
                .toList();
    }

    @Override
    public String getName() {
        return arenaName;
    }

    @Override
    public String getWorldName() {
        return worldName;
    }

    public abstract void placeBlocks();

    public abstract void removeBlocks();
}
