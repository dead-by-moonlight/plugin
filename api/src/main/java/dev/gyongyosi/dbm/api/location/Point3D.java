package dev.gyongyosi.dbm.api.location;

import java.util.Objects;

public class Point3D {
    private final Number x;
    private final Number y;
    private final Number z;

    public Point3D(Number x, Number y, Number z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }


    public Number distance(Point3D other) {
        return Math.sqrt(
                (Math.pow(other.getX().doubleValue(), 2) - Math.pow(getX().doubleValue(), 2)) +
                        (Math.pow(other.getY().doubleValue(), 2) - Math.pow(getY().doubleValue(), 2)) +
                        (Math.pow(other.getZ().doubleValue(), 2) - Math.pow(getZ().doubleValue(), 2))
        );
    }


    public final Number getX() {
        return x;
    }

    public final Number getY() {
        return y;
    }

    public final Number getZ() {
        return z;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point3D point3D)) return false;
        return x.equals(point3D.x) && y.equals(point3D.y) && z.equals(point3D.z);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public String toString() {
        return "Point3D{" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }
}
