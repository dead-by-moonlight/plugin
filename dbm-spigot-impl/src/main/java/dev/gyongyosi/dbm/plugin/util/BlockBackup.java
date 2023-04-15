package dev.gyongyosi.dbm.plugin.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

public record BlockBackup(Location location, Material material, BlockData blockData) {
}
