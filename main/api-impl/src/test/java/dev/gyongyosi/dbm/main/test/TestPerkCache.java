package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.main.game.player.PerkCache;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class TestPerkCache implements PerkCache {
    @Override
    public Collection<Class<? extends PerkCore>> getLastUsedPerks(UUID id) {
        return List.of();
    }

    @Override
    public void setLastUsedPerks(UUID id, Collection<Class<? extends PerkCore>> perks) {

    }

    @Override
    public void flush() {

    }
}
