package dev.gyongyosi.dbm.spigot.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.game.CreateArena;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.util.SpigotWorldObjectRecord;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class SpigotCreateArena extends CreateArena {


    public SpigotCreateArena(FileConfiguration fileConfiguration) {
        super(fileConfiguration.getValues(true));
    }

    public void spawnEverything() {
        for (BlockCoordinate c : getSurvivorSpawnpoints()) {
            SpigotConverter.getInstance().placeBlock(c, CreationSession.SURVIVOR_SPAWNPOINT_MATERIAL);
        }
        for (BlockCoordinate c : getKillerSpawnpoints()) {
            SpigotConverter.getInstance().placeBlock(c, CreationSession.KILLER_SPAWNPOINT_MATERIAL);
        }
        for (BlockCoordinate c : getExitLevers()) {
            SpigotConverter.getInstance().placeBlock(c, CreationSession.EXIT_LEVER_MATERIAL);
        }
        for (Position p : getHookPositions()) {
            SpigotConverter.getInstance().toLocation(p).getBlock().setType(CreationSession.HOOK_BLOCK_MATERIAL);
        }

        if (getLobbyCoordinate().isPresent()) {
            SpigotConverter.getInstance().toLocation(getLobbyCoordinate().get()).getBlock().setType(CreationSession.LOBBY_SPAWNPOINT_MATERIAL);
        }

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class).forEach(w -> {
            Set<SpigotWorldObjectRecord> records = getRecords(w.getConfigName());
            if (!records.isEmpty()) {
                records.forEach(r -> SpigotConverter.getInstance().placeBlock(r.getCoordinate(), Material.getMaterial(w.getMaterial())));
            }
        });
    }

    private Set<SpigotWorldObjectRecord> getRecords(String key) {
        List<SpigotWorldObjectRecord> recordList = (List<SpigotWorldObjectRecord>) settings.get(key);
        return new HashSet<>(recordList != null ? recordList : new ArrayList<>());
    }

    public void removeEverything() {
        for (BlockCoordinate c : getSurvivorSpawnpoints()) {
            SpigotConverter.getInstance().toLocation(c).getBlock().setType(Material.AIR);
        }
        for (BlockCoordinate c : getKillerSpawnpoints()) {
            SpigotConverter.getInstance().toLocation(c).getBlock().setType(Material.AIR);
        }
        for (BlockCoordinate c : getExitLevers()) {
            SpigotConverter.getInstance().toLocation(c).getBlock().setType(Material.AIR);
        }
        for (Position p : getHookPositions()) {
            SpigotConverter.getInstance().toLocation(p).getBlock().setType(Material.AIR);
        }
        if (getLobbyCoordinate().isPresent()) {
            SpigotConverter.getInstance().toLocation(getLobbyCoordinate().get()).getBlock().setType(Material.AIR);
        }

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class).forEach(w -> {
            Set<SpigotWorldObjectRecord> records = getRecords(w.getConfigName());
            if (!records.isEmpty()) {
                records.forEach(r -> SpigotConverter.getInstance().placeBlock(r.getCoordinate(), Material.AIR));
            }
        });
    }

    public boolean addWorldObject(BlockCoordinate blockCoordinate, WorldObjectConfig config) {
        String key = config.getConfigName();
        Set<SpigotWorldObjectRecord> records = getRecords(key);
        boolean result = records.add(new SpigotWorldObjectRecord(blockCoordinate, null));
        settings.put(key, new ArrayList<>(records));
        return result;
    }

    public boolean removeWorldObject(BlockCoordinate blockCoordinate, WorldObjectConfig config) {
        String key = config.getConfigName();
        Set<SpigotWorldObjectRecord> records = getRecords(key);
        if (records.isEmpty())
            return false;
        boolean result = records.remove(new SpigotWorldObjectRecord(blockCoordinate, null));
        settings.put(key, new ArrayList<>(records));
        return result;
    }

    public Optional<SpigotWorldObjectRecord> getWorldObjectRecord(BlockCoordinate blockCoordinate, WorldObjectConfig config) {
        String key = config.getConfigName();
        Set<SpigotWorldObjectRecord> records = getRecords(key);
        if (records.isEmpty())
            return Optional.empty();
        return records.stream()
                .filter(x -> x.equals(new SpigotWorldObjectRecord(blockCoordinate, null)))
                .findFirst();
    }

    public Optional<WorldObjectConfig> getWorldObjectConfig(BlockCoordinate blockCoordinate) {
        for (var c : DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class)) {
            var records = getRecords(c.getConfigName());
            var found = records.stream()
                    .filter(x -> x.equals(new SpigotWorldObjectRecord(blockCoordinate, null)))
                    .findFirst();
            if (found.isPresent()) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }
}
