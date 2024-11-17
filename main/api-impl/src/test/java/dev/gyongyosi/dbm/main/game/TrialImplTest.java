package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.event.player.both.PlayerMoveEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.HealthStateChangedEventImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;
import dev.gyongyosi.dbm.main.test.*;
import dev.gyongyosi.dbm.main.test.perk.TestPerk;
import dev.gyongyosi.dbm.main.util.Cache;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

class TrialImplTest {

    @BeforeEach
    void setUp() {
        TestAPI.registerTestComponents();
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

    @Test
    void testEventFilter() {
        TrialImpl trialImpl = new TestTrial();

        SurvivorImpl s = new TestSurvivor(UUID.randomUUID(), trialImpl);
        AuraImpl a = new TestAuraImpl(s);
        s.setAura(a);
        PerkImpl<? extends PerkCore> perk = ReflectionHelper.createPerk(TestPerk.class, s);
        s.addPerk((Perk<PerkCore>) perk);
        TestPerk core = (TestPerk) perk.getCore();
        trialImpl.joinGame(s);

        SurvivorImpl s2 = new TestSurvivor(UUID.randomUUID(), trialImpl);
        AuraImpl a2 = new TestAuraImpl(s2);
        s2.setAura(a2);
        PerkImpl<? extends PerkCore> perk2 = ReflectionHelper.createPerk(TestPerk.class, s2);
        s2.addPerk((Perk<PerkCore>) perk2);
        TestPerk core2 = (TestPerk) perk2.getCore();
        trialImpl.joinGame(s2);

        trialImpl.start(TrialStartTypeEnum.ADMIN);

        final var healthEvent = new HealthStateChangedEventImpl(s, HealthStateEnum.HEALTHY, HealthStateEnum.INJURED);
        trialImpl.runEvent(healthEvent);

        Assertions.assertEquals(1, core.getHealthCounter());
        Assertions.assertEquals(0, core2.getHealthCounter());

        final var healthEvent2 = new HealthStateChangedEventImpl(s2, HealthStateEnum.HEALTHY, HealthStateEnum.INJURED);
        trialImpl.runEvent(healthEvent2);

        Assertions.assertEquals(1, core.getHealthCounter());
        Assertions.assertEquals(1, core2.getHealthCounter());

        trialImpl.setObsession(s);
        final var moveEvent = new PlayerMoveEventImpl(s, new Position("asd", 1, 0, 1, 0, 0), new Position("asd", 1, 0, 1, 1, 0));
        trialImpl.runEvent(moveEvent);

        Assertions.assertEquals(0, core.getNotObsessionMoveCounter());
        Assertions.assertEquals(0, core2.getNotObsessionMoveCounter());
        Assertions.assertEquals(1, core.getObsessionMoveCounter());
        Assertions.assertEquals(1, core2.getObsessionMoveCounter());

    }
}
