package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.main.game.CreateArena;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class SpigotCreateArena extends CreateArena {

    private final FileConfiguration fileConfiguration;

    public SpigotCreateArena(DbmPlugin dbmPlugin, FileConfiguration fileConfiguration) {
        super(fileConfiguration.getValues(true));
        this.fileConfiguration = fileConfiguration;
    }

    public void spawnEverything() {
        /* TODO
        DeadByMoonlightAPI.getWorldObjects().forEach(wo -> {
            List<Point> points = worldObjects.containsKey(wo.getClass()) ? worldObjects.get(wo.getClass()) : new ArrayList<>();
            points.forEach(p -> p.placeBlock(worldName, wo.getCreatorItemStack().getType()));
        });*/

        for (BlockCoordinate c : getSurvivorSpawnpoints()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.GLOWSTONE);
        }
        for (BlockCoordinate c : getKillerSpawnpoints()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.REDSTONE_BLOCK);
        }

        if (getLobbyCoordinate().isPresent()) {
            ConvertUtil.toLocation(getLobbyCoordinate().get()).getBlock().setType(Material.IRON_BLOCK);

        }
    }

    public void removeEverything() {
        for (BlockCoordinate c : getSurvivorSpawnpoints()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.AIR);
        }
        for (BlockCoordinate c : getKillerSpawnpoints()) {
            ConvertUtil.toLocation(c).getBlock().setType(Material.AIR);
        }

        if (getLobbyCoordinate().isPresent()) {
            ConvertUtil.toLocation(getLobbyCoordinate().get()).getBlock().setType(Material.AIR);
        }
    }
}
