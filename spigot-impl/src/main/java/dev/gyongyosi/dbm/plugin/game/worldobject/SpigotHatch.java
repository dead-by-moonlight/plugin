package dev.gyongyosi.dbm.plugin.game.worldobject;

import dev.gyongyosi.dbm.helper.spigot.util.ConvertUtil;
import dev.gyongyosi.dbm.main.worldobject.HatchImpl;
import org.bukkit.Material;
import org.bukkit.block.data.Openable;

public class SpigotHatch extends HatchImpl {
    @Override
    protected void hide() {
        ConvertUtil.getBlock(worldObject.getBlockCoordinate()).setType(Material.AIR);
        game.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-1), materials.get(0));
        game.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-2), materials.get(1));
    }

    @Override
    protected void show() {
        ConvertUtil.placeBlock(worldObject.getBlockCoordinate(), Material.getMaterial(worldObject.getConfig().getMaterial()));
        game.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-1), Material.AIR.toString());
        game.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-2), Material.AIR.toString());
    }

    @Override
    protected void open() {
        var b = ConvertUtil.getBlock(worldObject.getBlockCoordinate());
        var data = b.getBlockData();
        if (data instanceof Openable o) {
            o.setOpen(true);
            b.setBlockData(o);
        }
    }

    @Override
    protected void close() {
        var b = ConvertUtil.getBlock(worldObject.getBlockCoordinate());
        var data = b.getBlockData();
        if (data instanceof Openable o) {
            o.setOpen(false);
            b.setBlockData(o);
        }
    }

    @Override
    public void revealLocation() {
        ConvertUtil.getBlock(worldObject.getBlockCoordinate()).setType(Material.IRON_TRAPDOOR);
    }
}
