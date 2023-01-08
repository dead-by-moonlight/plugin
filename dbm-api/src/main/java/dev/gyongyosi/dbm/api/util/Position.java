package dev.gyongyosi.dbm.api.util;

public record Position(String worldName, double x, double y, double z, double yaw, double pitch) {

    public BlockCoordinate toCoordinate() {
        return new BlockCoordinate(worldName, (int)Math.round(x), (int)Math.round(y), (int)Math.round(z), 0, 0, 0);
    }
}
