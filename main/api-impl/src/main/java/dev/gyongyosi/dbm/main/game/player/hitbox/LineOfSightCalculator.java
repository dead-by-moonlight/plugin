package dev.gyongyosi.dbm.main.game.player.hitbox;

import dev.gyongyosi.dbm.api.location.Point3D;
import dev.gyongyosi.dbm.api.location.Position;

import java.util.ArrayList;
import java.util.List;

public class LineOfSightCalculator {

    private LineOfSightCalculator() {}

    public static List<Point3D> calculateLineOfSight(Position player1, Position player2, boolean sneaking, double stepSize) {
        List<Point3D> points = new ArrayList<>();

        double dx = player2.getX().doubleValue() - player1.getX().doubleValue();
        double dy = player2.getY().doubleValue() - player1.getY().doubleValue();
        double dz = player2.getZ().doubleValue() - player1.getZ().doubleValue();

        // Calculate distance between players
        double distance = player1.distance(player2);

        // Calculate number of steps
        int steps = (int) Math.ceil(distance / stepSize);

        // Iterate through x, y, and z coordinates
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double x = player1.getX().doubleValue() + t * dx;
            double y = player1.getY().doubleValue() + t * dy;
            double z = player1.getZ().doubleValue() + t * dz;

            for (double j = 0.5; sneaking ? j < 1.5 : j <= 1.5; j+=0.5)
                points.add(new Point3D(x, y+j, z));
        }

        return points;
    }
}
