package dev.gyongyosi.dbm.api.location;

import java.util.Objects;

public class BlockCoordinate extends Point3D {
    private final String worldName;
    private final int faceX;
    private final int faceY;
    private final int faceZ;
    private final String faceAttached;

    public BlockCoordinate(String worldName, int x, int y, int z, int faceX, int faceY, int faceZ, String faceAttached) {
        super(x, y, z);
        this.worldName = worldName;
        this.faceX = faceX;
        this.faceY = faceY;
        this.faceZ = faceZ;
        this.faceAttached = faceAttached;
    }

    public String getWorldName() {
        return worldName;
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

    public final Position toPosition() {
        return new Position(worldName, getX().doubleValue() + 0.5, getY().doubleValue(), getZ().doubleValue() + 0.5, 0, 0);
    }

    public final BlockCoordinate addX(int x) {
        return new BlockCoordinate(this.worldName, this.getX().intValue() + x, getY().intValue(), getZ().intValue(), getFaceX(), getFaceY(),
                getFaceZ(), faceAttached);
    }

    public final BlockCoordinate addY(int y) {
        return new BlockCoordinate(this.worldName, this.getX().intValue(), getY().intValue() + y, getZ().intValue(), getFaceX(), getFaceY(),
                getFaceZ(), faceAttached);
    }

    public final BlockCoordinate addZ(int z) {
        return new BlockCoordinate(this.worldName, this.getX().intValue(), getY().intValue(), getZ().intValue() + z, getFaceX(), getFaceY(),
                getFaceZ(), faceAttached);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockCoordinate that)) return false;
        return super.equals(o) && worldName.equals(that.worldName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldName, getX(), getY(), getZ());
    }

    @Override
    public String toString() {
        return "BlockCoordinate{" +
                "x=" + getX() + '\'' +
                "y=" + getY() + '\'' +
                "z=" + getZ() + '\'' +
                "worldName='" + worldName + '\'' +
                ", faceX=" + faceX +
                ", faceY=" + faceY +
                ", faceZ=" + faceZ +
                ", faceAttached='" + faceAttached + '\'' +
                '}';
    }
}
