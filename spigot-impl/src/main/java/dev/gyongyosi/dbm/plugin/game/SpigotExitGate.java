package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.helper.spigot.util.ConvertUtil;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotBlockCoordinate;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.plugin.util.BlockBackup;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Switch;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SpigotExitGate extends ExitGateImpl {
    private List<BlockBackup> gateBlockBackupList;
    private final List<SpigotBlockCoordinate> gateBlockCoordinateList;

    public SpigotExitGate(BlockCoordinate lever, BlockCoordinate bottomLeft, BlockCoordinate topRight) {
        super(lever, bottomLeft, topRight);
        this.gateBlockCoordinateList = SpigotExitGate.getInBetween(bottomLeft, topRight);
    }

    @Override
    protected void openGate() {
        gateBlockBackupList = gateBlockCoordinateList.stream().map(ConvertUtil::getBlock).map(BlockBackup::new).toList();
        gateBlockCoordinateList.forEach(bc -> ConvertUtil.placeBlock(bc, Material.AIR));
        var block = ConvertUtil.getBlock(lever);
        var blockData = (Switch) block.getBlockData();
        blockData.setPowered(true);
        block.setBlockData(blockData);
    }

    @Override
    protected void closeGate() {
        gateBlockBackupList.forEach(BlockBackup::restore);
        var block = ConvertUtil.getBlock(lever);
        var blockData = (Switch) block.getBlockData();
        blockData.setPowered(false);
        block.setBlockData(blockData);
    }

    private static List<SpigotBlockCoordinate> getInBetween(BlockCoordinate bottomLeft, BlockCoordinate topRight) {
        List<SpigotBlockCoordinate> result = new ArrayList<>();
        boolean isRowX = bottomLeft.getX().intValue() == topRight.getX().intValue();
        int length;
        if (isRowX) {
            length = topRight.getZ().intValue() - bottomLeft.getZ().intValue();
        } else {
            length = topRight.getX().intValue() - bottomLeft.getX().intValue();
        }
        boolean direction = isRowX ? bottomLeft.getZ().intValue() < topRight.getZ().intValue() : bottomLeft.getX().intValue() < topRight.getX().intValue();
        for (int y = bottomLeft.getY().intValue(); y <= topRight.getY().intValue(); y++) {
            for (int i = direction ? 1 : -1; direction ? i < length : i > length; i += direction ? 1 : -1) {
                int x;
                int z;
                if (isRowX) {
                    x = bottomLeft.getX().intValue();
                    z = bottomLeft.getZ().intValue() + i;
                } else {
                    x = bottomLeft.getX().intValue() + i;
                    z = bottomLeft.getZ().intValue();
                }
                Block block = Objects.requireNonNull(Bukkit.getWorld(bottomLeft.getWorldName())).getBlockAt(x, y, z);
                result.add(ConvertUtil.toBlockCoordinate(block));
            }
        }
        return result;
    }
}
