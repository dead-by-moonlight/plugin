package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.helper.spigot.util.ConvertUtil;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotBlockCoordinate;
import dev.gyongyosi.dbm.main.game.CreateArena;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.util.SpigotWorldObjectRecord;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class SpigotCreateArena extends CreateArena {


    public SpigotCreateArena(FileConfiguration fileConfiguration) {
        super(fileConfiguration.getValues(true));
    }

    public void spawnEverything() {
        for (BlockCoordinate c : getSurvivorSpawnpoints()) {
            ConvertUtil.placeBlock(c, CreationSession.SURVIVOR_SPAWNPOINT_MATERIAL);
        }
        for (BlockCoordinate c : getKillerSpawnpoints()) {
            ConvertUtil.placeBlock(c, CreationSession.KILLER_SPAWNPOINT_MATERIAL);
        }
        for (BlockCoordinate c : getExitLevers()) {
            ConvertUtil.placeBlock(c, CreationSession.EXIT_LEVER_MATERIAL);
        }
        for (Position p : getHookPositions()) {
            ConvertUtil.toLocation(p).getBlock().setType(CreationSession.HOOK_BLOCK_MATERIAL);
        }

        if (getLobbyCoordinate().isPresent()) {
            ConvertUtil.toLocation(getLobbyCoordinate().get()).getBlock().setType(CreationSession.LOBBY_SPAWNPOINT_MATERIAL);
        }

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class).forEach(w -> {
            Set<SpigotWorldObjectRecord> records = getRecords(w.getConfigName());
            if (!records.isEmpty()) {
                records.forEach(r -> ConvertUtil.placeBlock(r.getCoordinate(), Material.getMaterial(w.getMaterial())));
            }
        });
    }

    private Set<SpigotWorldObjectRecord> getRecords(String key) {
        List<SpigotWorldObjectRecord> recordList = (List<SpigotWorldObjectRecord>) settings.get(key);
        return new HashSet<>(recordList != null ? recordList : new ArrayList<>());
    }

    public void removeEverything() {
        for (BlockCoordinate c : getSurvivorSpawnpoints()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.AIR);
        }
        for (BlockCoordinate c : getKillerSpawnpoints()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.AIR);
        }
        for (BlockCoordinate c : getExitLevers()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.AIR);
        }
        for (Position p : getHookPositions()) {
            ConvertUtil.toLocation(p).getBlock().setType(Material.AIR);
        }
        if (getLobbyCoordinate().isPresent()) {
            ConvertUtil.toLocation(getLobbyCoordinate().get()).getBlock().setType(Material.AIR);
        }

        DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class).forEach(w -> {
            Set<SpigotWorldObjectRecord> records = getRecords(w.getConfigName());
            if (!records.isEmpty()) {
                records.forEach(r -> ConvertUtil.placeBlock(r.getCoordinate(), Material.AIR));
            }
        });
    }

    public boolean addWorldObject(SpigotBlockCoordinate blockCoordinate, WorldObjectConfig config) {
        String key = config.getConfigName();
        Set<SpigotWorldObjectRecord> records = getRecords(key);
        boolean result = records.add(new SpigotWorldObjectRecord(blockCoordinate, null));
        settings.put(key, new ArrayList<>(records));
        return result;
    }

    public boolean removeWorldObject(SpigotBlockCoordinate blockCoordinate, WorldObjectConfig config) {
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
                .filter(x -> x.equals(new SpigotWorldObjectRecord((SpigotBlockCoordinate) blockCoordinate, null)))
                .findFirst();
    }

    public Optional<WorldObjectConfig> getWorldObjectConfig(BlockCoordinate blockCoordinate) {
        for (var c : DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class)) {
            var records = getRecords(c.getConfigName());
            var found = records.stream()
                    .filter(x -> x.equals(new SpigotWorldObjectRecord((SpigotBlockCoordinate) blockCoordinate, null)))
                    .findFirst();
            if (found.isPresent()) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }
}
