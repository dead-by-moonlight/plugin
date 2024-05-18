package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.util.reason.AuraReason;

import java.util.Optional;
import java.util.UUID;

public interface Aura {
    Optional<UUID> setVisibility(AuraReason reason);

    void removeVisibility(UUID uuid);

}
