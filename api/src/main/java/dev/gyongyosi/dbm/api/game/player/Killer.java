package dev.gyongyosi.dbm.api.game.player;

import dev.gyongyosi.dbm.api.game.reason.AlertReason;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;

import java.util.Optional;

public interface Killer extends DbmPlayer {
    Optional<Survivor> getCarrying();

    void alert(AlertReason reason, Position position);

    boolean isInTerrorRadius(BlockCoordinate blockCoordinate);

    boolean isInTerrorRadius(Position position);

    void attack(Survivor survivor);
}
