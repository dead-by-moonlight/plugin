package dev.gyongyosi.dbm.main.game.player.hitbox;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;

import static dev.gyongyosi.dbm.main.game.player.hitbox.MultipleFacingAttackDirectionEnum.*;
import static dev.gyongyosi.dbm.main.game.player.hitbox.MultipleFacingDirectionEnum.*;
import static dev.gyongyosi.dbm.main.game.player.hitbox.QuadrantEnum.*;

public class MultipleFacingHitCalculator {
    private static final Map<Set<MultipleFacingDirectionEnum>, BiPredicate<QuadrantEnum, MultipleFacingAttackDirectionEnum>> MULTIPLE_FACING_BLOCK_MAP = new HashMap<>();

    static {
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(NORTH), (q, a) -> (q == FIRST && a == TOWARDS_EAST) || (q == FOURTH && a == TOWARDS_WEST));
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(EAST), (q, a) -> (q == FIRST && a == TOWARDS_NORTH) || (q == SECOND && a == TOWARDS_SOUTH));
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(SOUTH), (q, a) -> (q == SECOND && a == TOWARDS_EAST) || (q == THIRD && a == TOWARDS_WEST));
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(WEST), (q, a) -> (q == THIRD && a == TOWARDS_SOUTH) || (q == FOURTH && a == TOWARDS_NORTH));

        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(NORTH, EAST), (q, a) -> {
            boolean defined = alreadyDefined(EnumSet.of(NORTH, EAST), q, a);
            if (defined)
                return true;
            switch (q) {
                case FIRST -> {
                    return a == TOWARDS_NORTH_EAST;
                }
                case THIRD -> {
                    return a == TOWARDS_SOUTH_WEST;
                }
                default -> {
                    return false;
                }
            }
        });
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(NORTH, SOUTH), (q, a) -> {
            switch (q) {
                case FIRST, SECOND -> {
                    return a == TOWARDS_NORTH_EAST || a == TOWARDS_EAST || a == TOWARDS_SOUTH_EAST;
                }
                case THIRD, FOURTH -> {
                    return a == TOWARDS_NORTH_WEST || a == TOWARDS_WEST || a == TOWARDS_SOUTH_WEST;
                }
                default -> {
                    return false;
                }
            }
        });
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(NORTH, WEST), (q, a) -> {
            boolean defined = alreadyDefined(EnumSet.of(NORTH, WEST), q, a);
            if (defined)
                return true;
            switch (q) {
                case SECOND -> {
                    return a == TOWARDS_SOUTH_EAST;
                }
                case FOURTH -> {
                    return a == TOWARDS_NORTH_WEST;
                }
                default -> {
                    return false;
                }
            }
        });
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(EAST, SOUTH), (q, a) -> {
            boolean defined = alreadyDefined(EnumSet.of(EAST, SOUTH), q, a);
            if (defined)
                return true;
            switch (q) {
                case SECOND -> {
                    return a == TOWARDS_SOUTH_EAST;
                }
                case FOURTH -> {
                    return a == TOWARDS_NORTH_WEST;
                }
                default -> {
                    return false;
                }
            }
        });
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(EAST, WEST), (q, a) -> {
            switch (q) {
                case FIRST, FOURTH -> {
                    return a == TOWARDS_NORTH_EAST || a == TOWARDS_NORTH || a == TOWARDS_NORTH_WEST;
                }
                case SECOND, THIRD -> {
                    return a == TOWARDS_SOUTH_EAST || a == TOWARDS_SOUTH || a == TOWARDS_SOUTH_WEST;
                }
                default -> {
                    return false;
                }
            }
        });
        MULTIPLE_FACING_BLOCK_MAP.put(EnumSet.of(SOUTH, WEST), (q, a) -> {
            boolean defined = alreadyDefined(EnumSet.of(SOUTH, WEST), q, a);
            if (defined)
                return true;
            switch (q) {
                case FIRST -> {
                    return a == TOWARDS_NORTH_EAST;
                }
                case THIRD -> {
                    return a == TOWARDS_SOUTH_WEST;
                }
                default -> {
                    return false;
                }
            }
        });
    }

    private MultipleFacingHitCalculator() {}

    private static boolean alreadyDefined(Set<MultipleFacingDirectionEnum> faces, QuadrantEnum quadrant, MultipleFacingAttackDirectionEnum attackDirection) {
        if (!faces.isEmpty()) {
            for (var face : faces) {
                if (MULTIPLE_FACING_BLOCK_MAP.getOrDefault(EnumSet.of(face), (q, a) -> false).test(quadrant, attackDirection)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isBlockedRecursive(Set<MultipleFacingDirectionEnum> faces, QuadrantEnum quadrant, MultipleFacingAttackDirectionEnum attackDirection) {
        var list = faces.stream().toList();
        if (faces.size() == 2) {
            return MULTIPLE_FACING_BLOCK_MAP.getOrDefault(faces, (q, a) -> false).test(quadrant, attackDirection);
        } else {
            for (int i = 0; i < list.size(); i++) {
                for (int j = 0; j < list.size(); j++) {
                    if (i == j)
                        continue;
                    var face1 = list.get(i);
                    var face2 = list.get(j);
                    if (isBlockedRecursive(EnumSet.of(face1, face2), quadrant, attackDirection))
                        return true;
                }
            }
        }
        return false;
    }

    public static boolean isBlocked(Set<MultipleFacingDirectionEnum> faces, MultipleFacingAttackDirectionEnum attackDirection, QuadrantEnum quadrant) {
        return MULTIPLE_FACING_BLOCK_MAP.getOrDefault(faces, (q,a) -> isBlockedRecursive(faces, q, a)).test(quadrant, attackDirection);
    }
}
