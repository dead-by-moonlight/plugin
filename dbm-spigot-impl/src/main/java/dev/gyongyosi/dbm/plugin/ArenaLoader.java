package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.plugin.game.SpigotPlayArena;
import dev.gyongyosi.dbm.plugin.util.ArenaFileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public final class ArenaLoader {

    private static DbmPlugin plugin;

    private static final Map<String, Arena> arenas = new HashMap<>();

    static void initialize(DbmPlugin main) {
        plugin = main;
        arenas.clear();
        File arenaDir = new File(plugin.getDataFolder(), "arenas");
        if (!arenaDir.exists())
            arenaDir.mkdir();
        plugin.saveResource("arena.yml", true);
        File arenaFile = new File(plugin.getDataFolder() + "/arena.yml");
        YamlConfiguration defaults = YamlConfiguration.loadConfiguration(arenaFile);
        for (File f : Objects.requireNonNull(arenaDir.listFiles())) {
            if (!f.getName().contains("."))
                continue;
            if (!f.getName().substring(f.getName().lastIndexOf(".") + 1).equals("yml"))
                continue;

            ArenaFileConfiguration yaml = ArenaFileConfiguration.loadConfiguration(f);
            yaml.setDefaults(defaults);
            Arena arena = new SpigotPlayArena(plugin, yaml);
            arenas.put(arena.getName(), arena);
        }
        arenaFile.delete();
    }

    public static List<Arena> getArenas(){
        return new ArrayList<>(arenas.values());
    }

    public static Optional<Arena> getArena(String name){
        return Optional.ofNullable(arenas.get(name));
    }

    public static List<String> getArenaNames(){
        return new ArrayList<>(arenas.keySet());
    }


    // TODO: Usage
    public static void reloadArena(String name){
        getArena(name).ifPresent(w -> {
            arenas.remove(w.getName()); plugin.removeGame(w);});
        File arenaDir = new File(plugin.getDataFolder(), "arenas");
        plugin.saveResource("arena.yml", true);
        File arenaFile = new File(plugin.getDataFolder() + "/arena.yml");
        YamlConfiguration defaults = YamlConfiguration.loadConfiguration(arenaFile);
        for (File f : Objects.requireNonNull(arenaDir.listFiles())) {
            if (f.getName().equals(name + ".yml")) {
                YamlConfiguration yaml = YamlConfiguration.loadConfiguration(f);
                yaml.setDefaults(defaults);
                Arena arena = new SpigotPlayArena(plugin, yaml);
                arenas.put(arena.getName(), arena);
                plugin.addGame(arena);
                break;
            }
        }
        arenaFile.delete();
    }
}