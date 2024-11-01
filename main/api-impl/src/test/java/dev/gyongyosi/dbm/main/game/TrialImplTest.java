package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.main.SingleThreadApi;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.test.*;
import dev.gyongyosi.dbm.main.util.Cache;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

class TrialImplTest {

    @BeforeEach
    void setUp() {
        try {
            var f = ApiHolder.class.getDeclaredField("deadByMoonlightApi");
            f.setAccessible(true);
            f.set(null, new SingleThreadApi(null, new TestPerkCache()));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testJoinLeaveGameCache() {
        TrialImpl trialImpl = new TestTrial();

        UUID uuid = UUID.randomUUID();
        SurvivorImpl s = new TestSurvivor(uuid, trialImpl);
        AuraImpl a = new TestAuraImpl(s);
        s.setAura(a);

        trialImpl.joinGame(s);

        Assertions.assertTrue(Cache.getPlayer(uuid).isPresent());
        Assertions.assertEquals(uuid, Cache.getPlayer(uuid).get().getId());
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.addPlayerCache(uuid, s));

        trialImpl.leaveGame(s);

        Assertions.assertEquals(Optional.empty(), Cache.getPlayer(uuid));
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.removePlayerCache(uuid));

        KillerImpl k = new TestKiller(uuid, trialImpl);
        AuraImpl a2 = new TestAuraImpl(k);
        k.setAura(a2);

        trialImpl.joinGame(k);

        Assertions.assertTrue(Cache.getPlayer(uuid).isPresent());
        Assertions.assertEquals(uuid, Cache.getPlayer(uuid).get().getId());
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.addPlayerCache(uuid, k));

        trialImpl.leaveGame(k);

        Assertions.assertEquals(Optional.empty(), Cache.getPlayer(uuid));
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.removePlayerCache(uuid));
    }
}
