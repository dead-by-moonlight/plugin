package dev.gyongyosi.dbm.spigot.game.player.cache;

import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.main.game.player.PerkCache;

import java.util.*;

public class MemoryPerkCache implements PerkCache {

    protected final HashMap<UUID, Collection<Class<? extends PerkCore>>> lastUsedPerks = new HashMap<>();

    @Override
    public Collection<Class<? extends PerkCore>> getLastUsedPerks(UUID id) {
        return Optional.ofNullable(lastUsedPerks.get(id)).orElse(Collections.emptyList());
    }

    @Override
    public void setLastUsedPerks(UUID id, Collection<Class<? extends PerkCore>> perks) {
        lastUsedPerks.put(id, perks);
    }

    @Override
    public void flush() {
        // In Memory Cache, there is nothing to flush to disk.
    }
}
