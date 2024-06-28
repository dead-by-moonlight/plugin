package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.test.TestAuraImpl;
import dev.gyongyosi.dbm.main.test.TestGame;
import dev.gyongyosi.dbm.main.test.TestKiller;
import dev.gyongyosi.dbm.main.test.TestSurvivor;
import dev.gyongyosi.dbm.main.util.Cache;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

class GameImplTest {

    @Test
    void testJoinLeaveGameCache() {
        GameImpl gameImpl = new TestGame();

        UUID uuid = UUID.randomUUID();
        SurvivorImpl s = new TestSurvivor(uuid, gameImpl);
        AuraImpl a = new TestAuraImpl(s);
        s.setAura(a);

        gameImpl.joinGame(s);

        Assertions.assertTrue(Cache.getPlayer(uuid).isPresent());
        Assertions.assertEquals(uuid, Cache.getPlayer(uuid).get().getId());
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.addPlayerCache(uuid, s));

        gameImpl.leaveGame(s);

        Assertions.assertEquals(Optional.empty(), Cache.getPlayer(uuid));
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.removePlayerCache(uuid));

        KillerImpl k = new TestKiller(uuid, gameImpl);
        AuraImpl a2 = new TestAuraImpl(k);
        k.setAura(a2);

        gameImpl.joinGame(k);

        Assertions.assertTrue(Cache.getPlayer(uuid).isPresent());
        Assertions.assertEquals(uuid, Cache.getPlayer(uuid).get().getId());
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.addPlayerCache(uuid, k));

        gameImpl.leaveGame(k);

        Assertions.assertEquals(Optional.empty(), Cache.getPlayer(uuid));
        Assertions.assertThrows(IllegalStateException.class, () -> Cache.removePlayerCache(uuid));
    }
}
