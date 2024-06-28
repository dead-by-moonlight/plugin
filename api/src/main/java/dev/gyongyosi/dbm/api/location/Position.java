package dev.gyongyosi.dbm.api.location;

import java.util.Objects;

public class Position extends Point3D {

    private final String worldName;
    private final double yaw;
    private final double pitch;

    public Position(String worldName, double x, double y, double z, double yaw, double pitch) {
        super(x, y, z);
        this.worldName = worldName;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public String getWorldName() {
        return worldName;
    }

    public double getYaw() {
        return yaw;
    }

    public double getPitch() {
        return pitch;
    }

    public double distance(Position other) {
        return Math.sqrt(Math.pow(getX().doubleValue() - other.getX().doubleValue(), 2) + Math.pow(getY().doubleValue() - other.getY().doubleValue(), 2) + Math.pow(getZ().doubleValue() - other.getZ().doubleValue(), 2));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position position)) return false;
        return Double.compare(position.yaw, yaw) == 0 && Double.compare(position.pitch, pitch) == 0 && worldName.equals(position.worldName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldName, yaw, pitch);
    }

    @Override
    public String toString() {
        return "Position{" +
                "x=" + getX() +
                ", y=" + getY() +
                ", z=" + getZ() +
                ", pitch=" + pitch +
                ", yaw=" + yaw +
                ", worldName=" + worldName +
                '}';
    }
}
