package dev.gyongyosi.dbm.spigot;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.game.Arena;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.spigot.arena.ArenaFileConfiguration;
import dev.gyongyosi.dbm.spigot.game.SpigotPlayArena;
import dev.gyongyosi.dbm.spigot.util.SpigotWorldObjectRecord;
import org.bukkit.Bukkit;
import org.bukkit.WorldCreator;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.*;

public final class ArenaLoader {

    private static DbmPlugin plugin;

    private static final Map<String, Map<String, Object>> arenas = new HashMap<>();
    private static final Map<String, String> arenaErrorMessageMap = new HashMap<>();
    private static final String ARENAS_STRING = "arenas";

    private ArenaLoader() {

    }

    static void initialize(DbmPlugin main) {
        if (plugin != null) {
            throw new IllegalStateException("ArenaLoader is already initialized.");
        }
        plugin = main;
        arenas.clear();
        File arenaDir = new File(plugin.getDataFolder(), ARENAS_STRING);
        if (!arenaDir.exists())
            arenaDir.mkdir();
        for (File f : Objects.requireNonNull(arenaDir.listFiles())) {
            addArena(f);
        }
    }

    public static boolean isArenaLoaded(String name) {
        return arenas.containsKey(name);
    }

    public static List<String> getArenaNames() {
        return new ArrayList<>(arenas.keySet());
    }

    public static List<Map.Entry<String, String>> getArenaErrorEntries() {
        return new ArrayList<>(arenaErrorMessageMap.entrySet());
    }

    public static void reloadArena(String name) {
        arenas.remove(name);
        plugin.removeGame(name);
        File arenaDir = new File(plugin.getDataFolder(), ARENAS_STRING);
        for (File f : Objects.requireNonNull(arenaDir.listFiles())) {
            if (f.getName().equals(name + ".yml")) {
                addArena(f);
                break;
            }
        }
    }

    private static void addArena(File f) {
        if (f.getName().endsWith(".yml")) {
            Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
            try (InputStream input = new FileInputStream(f)) {
                Map<String, Object> yamlData = yaml.load(input);
                if (yamlData.get("worldname") == null) {
                    plugin.getLogger().severe("Arena '" + f.getName() + "' could not be loaded due to invalid configuration. Error: worldname is null.");
                    return;
                }
                final var worldName = yamlData.get("worldname").toString();
                if (Bukkit.getServer().getWorld(worldName) == null) {
                    // World was not loaded in by Spigot
                    WorldCreator.name(worldName).createWorld();
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            final ArenaFileConfiguration arenaFileConfiguration = ArenaFileConfiguration.loadConfiguration(f);
            if (!Objects.equals(arenaFileConfiguration.getString("name"), f.getName().substring(0, f.getName().length() - 4))) {
                plugin.getLogger().severe("Arena '" + f.getName() + "' could not be loaded due to invalid configuration. Error: The Arena name and file name do not match!");
                return;
            }
            try {
                Map<String, Object> map = arenaFileConfiguration.getValues(true);
                updateConfigs(map);
                Arena arena = new SpigotPlayArena(plugin, map, 0, null);
                arenas.put(arena.getName(), map);
                arenaErrorMessageMap.remove(arena.getName());
            } catch (InvalidArenaException e) {
                plugin.getLogger().severe("Arena '" + f.getName() + "' could not be loaded due to invalid configuration. Error(s):\n" + e.getMessage());
                arenaErrorMessageMap.put(f.getName().substring(0, f.getName().length() - 4), e.getMessage());
            }
        }
    }

    private static void updateConfigs(Map<String, Object> map) {
        for (var config : ApiHolder.getApi().getConfigsOfType(WorldObjectConfig.class)) {
            var globalConfig = config.getDefaultArenaGlobalConfig();
            String globalConfigPrefix = "globalConfigs.";
            for (var globalEntry : globalConfig.entrySet()) {
                if (!map.containsKey(globalConfigPrefix + globalEntry.getKey())) {
                    map.put(globalConfigPrefix + globalEntry.getKey(), globalEntry.getValue());
                }
            }
            var objectConfigOpt = config.getDefaultArenaObjectConfig();
            if (objectConfigOpt.isPresent()) {
                var objectConfig = objectConfigOpt.get();
                var records = (List<SpigotWorldObjectRecord>) map.get(config.getConfigName());
                if (records != null) {
                    for (var objectRecord : records) {
                        for (var objectEntry : objectConfig.entrySet()) {
                            if (!objectRecord.getObjectConfigs().containsKey(objectEntry.getKey())) {
                                objectRecord.getObjectConfigs().put(objectEntry.getKey(), objectEntry.getValue());
                            }
                        }
                    }
                }
            }
        }
    }

    static boolean deleteArena(String name) {
        arenas.remove(name);
        plugin.removeGame(name);
        arenaErrorMessageMap.remove(name);
        File arenaDir = new File(plugin.getDataFolder(), ARENAS_STRING);
        File arenaFile = null;
        for (File f : Objects.requireNonNull(arenaDir.listFiles())) {
            if (f.getName().equals(name + ".yml")) {
                arenaFile = f;
                break;
            }
        }
        if (arenaFile == null) {
            Bukkit.getLogger().severe("Arena deletion was unsuccessful due to an error. Arena '" + name + "' was not found.");
            return false;
        }
        if (!arenaFile.renameTo(new File(plugin.getDataFolder() + "/arenas", name + "_" + Date.from(Instant.now()).getTime() + ".bak"))) {
            Bukkit.getLogger().severe("Arena deletion was unsuccessful due to an unknown error.");
            return false;
        }
        return true;
    }

    public static String getErrorMessage(String arenaName) {
        return arenaErrorMessageMap.get(arenaName);
    }

    public static Map<String, Object> getArenaConfiguration(String arenaName) {
        NestedLinkedHashMap map = new NestedLinkedHashMap();
        Map<String, Object> arenaMap = arenas.get(arenaName);
        if (arenaMap == null)
            return null;
        map.putAll(arenas.get(arenaName));
        return map;
    }
}