package dev.gyongyosi.dbm.plugin.game.worldobject;

import dev.gyongyosi.dbm.main.worldobject.HatchImpl;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Material;

public class SpigotHatch extends HatchImpl {
    @Override
    protected void hide() {
        ConvertUtil.getBlock(worldObject.getBlockCoordinate()).setType(Material.AIR);
    }

    @Override
    public void revealLocation() {
        ConvertUtil.getBlock(worldObject.getBlockCoordinate()).setType(Material.IRON_TRAPDOOR);
    }
}
