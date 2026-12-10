package dev.gyongyosi.dbm.spigot.game;

import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.type.Switch;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SpigotExitGate extends ExitGateImpl {
    private final SpigotTrial trial;
    private List<BlockState> gateBlockBackupList;
    private final List<BlockCoordinate> gateBlockCoordinateList;

    public SpigotExitGate(SpigotTrial trial, BlockCoordinate lever, BlockCoordinate bottomLeft, BlockCoordinate topRight) {
        super(lever, bottomLeft, topRight);
        this.trial = trial;
        this.gateBlockCoordinateList = SpigotExitGate.getInBetween(bottomLeft, topRight);
    }

    @Override
    protected void openGate() {
        gateBlockBackupList = gateBlockCoordinateList.stream()
                .map(SpigotConverter.getInstance()::getBlock)
                .map(trial::rememberBlock)
                .toList();
        gateBlockCoordinateList.forEach(bc -> SpigotConverter.getInstance().placeBlock(bc, Material.AIR));
        var block = SpigotConverter.getInstance().getBlock(lever);
        var blockData = (Switch) block.getBlockData();
        blockData.setPowered(true);
        block.setBlockData(blockData);
    }

    @Override
    protected void closeGate() {
        gateBlockBackupList.forEach(state -> state.update(true, false));
        var block = SpigotConverter.getInstance().getBlock(lever);
        var blockData = (Switch) block.getBlockData();
        blockData.setPowered(false);
        block.setBlockData(blockData);
    }

    private static List<BlockCoordinate> getInBetween(BlockCoordinate bottomLeft, BlockCoordinate topRight) {
        List<BlockCoordinate> result = new ArrayList<>();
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
                result.add(SpigotConverter.getInstance().toBlockCoordinate(block));
            }
        }
        return result;
    }
}
