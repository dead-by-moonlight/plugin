package dev.gyongyosi.dbm.api.util;

import java.util.Objects;

public class BlockCoordinate {
    private final String worldName;
    private final int x;
    private final int y;
    private final int z;
    private final int faceX;
    private final int faceY;
    private final int faceZ;
    private final String faceAttached;

    public BlockCoordinate(String worldName, int x, int y, int z, int faceX, int faceY, int faceZ, String faceAttached) {
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.faceX = faceX;
        this.faceY = faceY;
        this.faceZ = faceZ;
        this.faceAttached = faceAttached;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public int getFaceX() {
        return faceX;
    }

    public int getFaceY() {
        return faceY;
    }

    public int getFaceZ() {
        return faceZ;
    }

    public String getFaceAttached() {
        return faceAttached;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockCoordinate that)) return false;
        return x == that.x && y == that.y && z == that.z && worldName.equals(that.worldName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldName, x, y, z);
    }
}
