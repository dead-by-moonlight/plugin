package dev.gyongyosi.dbm.api.interfaces.game.player;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.api.util.reason.AlertReason;

import java.util.Optional;

public interface Killer extends DbmPlayer {
    Optional<Survivor> getCarrying();

    void alert(AlertReason reason, Position position);

    boolean isInTerrorRadius(BlockCoordinate blockCoordinate);

    boolean isInTerrorRadius(Position position);

    void attack(Survivor survivor);
}
