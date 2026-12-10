package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.game.perk.PerkCore;

import java.util.Collection;
import java.util.UUID;

public interface PerkCache extends AutoCloseable {
    Collection<Class<? extends PerkCore>> getLastUsedPerks(UUID id);
    void setLastUsedPerks(UUID id, Collection<Class<? extends PerkCore>> perks);
    void flush();

    @Override
    default void close() {
        flush();
    }
}
