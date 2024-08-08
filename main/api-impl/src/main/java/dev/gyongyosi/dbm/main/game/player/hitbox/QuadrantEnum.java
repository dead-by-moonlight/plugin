package dev.gyongyosi.dbm.main.game.player.hitbox;

import dev.gyongyosi.dbm.api.location.Point3D;

public enum QuadrantEnum {
    FIRST,
    SECOND,
    THIRD,
    FOURTH;

    public static QuadrantEnum fromPoint3D(Point3D point3D) {
        double fractionX = point3D.getX().doubleValue() % 1;
        double fractionZ = point3D.getZ().doubleValue() % 1;
        double centerX = fractionX >= 0 ? 0.5 : -0.5;
        double centerZ = fractionZ >= 0 ? 0.5 : -0.5;

        if (fractionX < centerX) {
            if (fractionZ < centerZ) {
                return QuadrantEnum.FOURTH;
            } else {
                return QuadrantEnum.THIRD;
            }
        } else {
            if (fractionZ < centerZ) {
                return QuadrantEnum.FIRST;
            } else {
                return QuadrantEnum.SECOND;
            }
        }
    }
}
