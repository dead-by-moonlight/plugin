package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.Position;

public record WorldObjectRecord(String className, BlockCoordinate blockCoordinate, Position position) {
}
