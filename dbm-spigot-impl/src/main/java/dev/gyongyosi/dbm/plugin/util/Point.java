package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Rotatable;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Point implements ConfigurationSerializable {
    private static final HashMap<BlockFace, Integer> facingDictionary = new HashMap<>();

    static {
        facingDictionary.put(BlockFace.SELF, -1);
        facingDictionary.put(BlockFace.NORTH, 0);
        facingDictionary.put(BlockFace.EAST, 1);
        facingDictionary.put(BlockFace.SOUTH, 2);
        facingDictionary.put(BlockFace.WEST, 3);
        facingDictionary.put(BlockFace.NORTH_NORTH_EAST, 4);
        facingDictionary.put(BlockFace.NORTH_EAST, 5);
        facingDictionary.put(BlockFace.EAST_NORTH_EAST, 6);
        facingDictionary.put(BlockFace.EAST_SOUTH_EAST, 7);
        facingDictionary.put(BlockFace.SOUTH_EAST, 8);
        facingDictionary.put(BlockFace.SOUTH_SOUTH_EAST, 9);
        facingDictionary.put(BlockFace.SOUTH_SOUTH_WEST, 10);
        facingDictionary.put(BlockFace.SOUTH_WEST, 11);
        facingDictionary.put(BlockFace.WEST_SOUTH_WEST, 12);
        facingDictionary.put(BlockFace.WEST_NORTH_WEST, 13);
        facingDictionary.put(BlockFace.NORTH_WEST, 14);
        facingDictionary.put(BlockFace.NORTH_NORTH_WEST, 15);
    }

    public final double x;
    public final double y;
    public final double z;
    public final int facing;
    public final double yaw;
    public final double pitch;

    public Point(double x, double y, double z, BlockData blockData) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = 0;
        this.pitch = 0;
        if (blockData instanceof Directional){
            facing = facingDictionary.getOrDefault(((Directional)blockData).getFacing(), -1);
        }
        else if (blockData instanceof Rotatable){
            facing = facingDictionary.getOrDefault(((Rotatable)blockData).getRotation(), -1);
        }
        else
            this.facing = -1;
    }

    public Point(BlockCoordinate blockCoordinate) {
        this.x = blockCoordinate.x();
        this.y = blockCoordinate.y();
        this.z = blockCoordinate.z();
        this.yaw = 0;
        this.pitch = 0;
        this.facing = getBlockFace(blockCoordinate.faceX(), blockCoordinate.faceY(), blockCoordinate.faceZ());
    }

    private int getBlockFace(int faceX, int faceY, int faceZ) {
        for (BlockFace face : BlockFace.values()) {
            if (face.getModX() == faceX && face.getModY() == faceY && face.getModZ() == faceZ)
                return facingDictionary.get(face);
        }
        return -1;
    }

    public Point(Location location){
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
        this.facing = -1;
    }

    public Point(double x, double y, double z, double yaw, double pitch){
        this.x = x;
        this.y = y;
        this.z = z;
        this.facing = -1;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Point(Map<String, Object> map){
        this.x = (double)map.get("x");
        this.y = (double)map.get("y");
        this.z = (double)map.get("z");
        this.pitch = (double)map.get("pitch");
        this.yaw = (double)map.get("yaw");
        this.facing = (int)map.get("facing");
    }

    @Override
    public int hashCode() {
        return Objects.hash(Math.floor(x), Math.floor(y), Math.floor(z));
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof Point){
            Point other = (Point)obj;
            if ((yaw <= 0.0000001 && pitch <= 0.0000001) || (other.yaw <= 0.0000001 && other.pitch <= 0.0000001))
                return equal(x, other.x) && equal(y, other.y) && equal(z, other.z);
            else
                return equal(x, other.x) && equal(y, other.y) && equal(z, other.z) && equal(yaw, other.yaw) && equal(pitch, other.pitch);
        }
        return false;
    }

    private boolean equal(double a, double b){
        return Math.abs(Math.floor(a) - Math.floor(b)) <= 0.0000001;
    }

    public Location toLocation(String worldName){
        return new Location(Bukkit.getWorld(worldName), x, y, z, (float)yaw, (float)pitch);
    }

    public BlockCoordinate toBlockCoordinate(String worldName) {
        BlockFace bf = getFacing();
        return new BlockCoordinate(worldName, (int)Math.round(x), (int)Math.round(y), (int)Math.round(z), bf.getModX(), bf.getModY(), bf.getModZ());
    }

    public void placeBlock(String worldName, Material material){
        Block block = toLocation(worldName).getBlock();
        block.setType(material);
        BlockData blockData = Bukkit.createBlockData(material);
        if (blockData instanceof Directional){
            Directional directional = (Directional) blockData;
            directional.setFacing(getFacing());
            block.setBlockData(directional);
        }
        else if (blockData instanceof Rotatable){
            Rotatable rotatable = (Rotatable) blockData;
            rotatable.setRotation(getFacing());
            block.setBlockData(rotatable);
        }
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("x", x);
        map.put("y", y);
        map.put("z", z);
        map.put("pitch", pitch);
        map.put("yaw", yaw);
        map.put("facing", facing);
        return map;
    }

    public BlockFace getFacing(){
        for (Map.Entry<BlockFace, Integer> entry : Point.facingDictionary.entrySet()){
            if (entry.getValue() == facing)
                return entry.getKey();
        }
        return BlockFace.NORTH;
    }
}
