package dev.gyongyosi.dbm.spigot.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

public record BlockBackup(Location location, Material material, BlockData blockData) {

    public BlockBackup(Block block) {
        this(block.getLocation(), block.getType(), block.getBlockData());
    }

    public void restore() {
        location.getBlock().setType(material);
        location.getBlock().setBlockData(blockData);
    }
}
