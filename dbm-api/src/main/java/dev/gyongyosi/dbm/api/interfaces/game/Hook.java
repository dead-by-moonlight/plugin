package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.Position;

import java.util.Optional;

public interface Hook {
    Optional<Survivor> getSurvivor();

    Aura getAura();

    Position getPlayerPosition();

    default boolean isFree() {
        return getSurvivor().isEmpty();
    }
}
