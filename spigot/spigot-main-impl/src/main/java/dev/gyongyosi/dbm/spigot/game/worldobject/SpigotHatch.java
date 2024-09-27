package dev.gyongyosi.dbm.spigot.game.worldobject;

import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.worldobject.HatchImpl;
import org.bukkit.Material;
import org.bukkit.block.data.Openable;

public class SpigotHatch extends HatchImpl {
    @Override
    protected void hide() {
        SpigotConverter.getInstance().getBlock(worldObject.getBlockCoordinate()).setType(Material.AIR);
        trial.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-1), materials.get(0));
        trial.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-2), materials.get(1));
    }

    @Override
    protected void show() {
        super.show();
        SpigotConverter.getInstance().placeBlock(worldObject.getBlockCoordinate(), Material.getMaterial(worldObject.getConfig().getMaterial()));
        trial.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-1), Material.AIR.toString());
        trial.getArena().setMaterial(worldObject.getBlockCoordinate().addY(-2), Material.AIR.toString());
    }

    @Override
    protected void open() {
        var b = SpigotConverter.getInstance().getBlock(worldObject.getBlockCoordinate());
        var data = b.getBlockData();
        if (data instanceof Openable o) {
            o.setOpen(true);
            b.setBlockData(o);
        }
    }

    @Override
    protected void close() {
        var b = SpigotConverter.getInstance().getBlock(worldObject.getBlockCoordinate());
        var data = b.getBlockData();
        if (data instanceof Openable o) {
            o.setOpen(false);
            b.setBlockData(o);
        }
    }

    @Override
    public void revealLocation() {
        SpigotConverter.getInstance().getBlock(worldObject.getBlockCoordinate()).setType(Material.IRON_TRAPDOOR);
    }
}
