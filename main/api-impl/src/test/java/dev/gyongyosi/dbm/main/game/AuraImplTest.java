package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.main.SingleThreadApi;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.test.TestAuraImpl;
import dev.gyongyosi.dbm.main.test.TestPerkCache;
import dev.gyongyosi.dbm.main.test.TestSurvivor;
import dev.gyongyosi.dbm.main.test.TestTrial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class AuraImplTest {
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
    void testAdd() {
        TrialImpl trialImpl = new TestTrial();

        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();

        SurvivorImpl survivorImpl1 = new TestSurvivor(uuid1, trialImpl);
        SurvivorImpl survivorImpl2 = new TestSurvivor(uuid2, trialImpl);

        AuraImpl auraImpl1 = new TestAuraImpl(survivorImpl1);
        AuraImpl auraImpl2 = new TestAuraImpl(survivorImpl2);
        survivorImpl1.setAura(auraImpl1);
        survivorImpl2.setAura(auraImpl2);

        Assertions.assertFalse(((AuraImpl) survivorImpl1.getAura()).isSeenBy(survivorImpl2));
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));

        survivorImpl1.getAura().setVisibility(new AuraReasonBuilder().setVisibility(true).setDbmPlayer(survivorImpl2).build());
        Assertions.assertTrue(((AuraImpl) survivorImpl1.getAura()).getPlayers().contains(survivorImpl2));
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));

        survivorImpl1.getAura().setVisibility(new AuraReasonBuilder().setCounter(true).setDbmPlayer(survivorImpl2).build());
        Assertions.assertTrue(((AuraImpl) survivorImpl1.getAura()).getPlayers().isEmpty());
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));
    }

    @Test
    void testRemove() {
        TrialImpl trialImpl = new TestTrial();

        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();

        SurvivorImpl survivorImpl1 = new TestSurvivor(uuid1, trialImpl);
        SurvivorImpl survivorImpl2 = new TestSurvivor(uuid2, trialImpl);

        AuraImpl auraImpl1 = new TestAuraImpl(survivorImpl1);
        AuraImpl auraImpl2 = new TestAuraImpl(survivorImpl2);
        survivorImpl1.setAura(auraImpl1);
        survivorImpl2.setAura(auraImpl2);

        Assertions.assertFalse(((AuraImpl) survivorImpl1.getAura()).isSeenBy(survivorImpl2));
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));

        UUID first = survivorImpl1.getAura().setVisibility(new AuraReasonBuilder().setVisibility(true).setDbmPlayer(survivorImpl2).build()).orElseThrow();
        Assertions.assertTrue(((AuraImpl) survivorImpl1.getAura()).getPlayers().contains(survivorImpl2));
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));

        UUID second = survivorImpl1.getAura().setVisibility(new AuraReasonBuilder().setCounter(true).setDbmPlayer(survivorImpl2).build()).orElseThrow();
        Assertions.assertTrue(((AuraImpl) survivorImpl1.getAura()).getPlayers().isEmpty());
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));

        survivorImpl1.getAura().removeVisibility(second);
        Assertions.assertTrue(((AuraImpl) survivorImpl1.getAura()).getPlayers().contains(survivorImpl2));
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));

        survivorImpl1.getAura().removeVisibility(first);
        Assertions.assertTrue(((AuraImpl) survivorImpl1.getAura()).getPlayers().isEmpty());
        Assertions.assertFalse(((AuraImpl) survivorImpl2.getAura()).isSeenBy(survivorImpl1));
    }
}
