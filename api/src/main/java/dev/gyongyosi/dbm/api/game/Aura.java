package dev.gyongyosi.dbm.api.game;

import dev.gyongyosi.dbm.api.game.reason.AuraReason;

import java.util.Optional;
import java.util.UUID;

public interface Aura {
    Optional<UUID> setVisibility(AuraReason reason);

    void removeVisibility(UUID uuid);

}
