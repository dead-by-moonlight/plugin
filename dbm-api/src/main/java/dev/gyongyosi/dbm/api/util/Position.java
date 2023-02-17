package dev.gyongyosi.dbm.api.util;

public class Position {

    private final String worldName;
    private final double x;
    private final double y;
    private final double z;
    private final double yaw;
    private final double pitch;

    public Position(String worldName, double x, double y, double z, double yaw, double pitch) {
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public String getWorldName() {
        return worldName;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public double getYaw() {
        return yaw;
    }

    public double getPitch() {
        return pitch;
    }
}
