package dev.gyongyosi.dbm.api.game;

import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.location.Position;

import java.util.Optional;

public interface Hook {
    Optional<Survivor> getSurvivor();

    Aura getAura();

    Position getPlayerPosition();

    default boolean isFree() {
        return getSurvivor().isEmpty();
    }
}
