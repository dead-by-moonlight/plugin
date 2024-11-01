package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.main.SingleThreadApi;
import dev.gyongyosi.dbm.main.event.player.survivor.ItemInteractionEventImpl;
import dev.gyongyosi.dbm.main.test.TestAPI;
import dev.gyongyosi.dbm.main.test.TestPerkCache;
import dev.gyongyosi.dbm.main.test.TestSurvivor;
import dev.gyongyosi.dbm.main.test.TestTrial;
import dev.gyongyosi.dbm.main.test.gamecomponent.TestGameComponentCore;
import dev.gyongyosi.dbm.main.test.item.TestItemCoreOne;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class GameComponentEventHandlingTest {

    @BeforeAll
    static void init() {
        TestAPI.registerTestComponents();
    }

    @BeforeEach
    void setUp() {
        TestGameComponentCore.resetStartItemCounter();
    }

    @Test
    void test() {
        try {
            var f = ApiHolder.class.getDeclaredField("deadByMoonlightApi");
            f.setAccessible(true);
            f.set(null, new SingleThreadApi(null, new TestPerkCache()));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        var game = new TestTrial();
        var survivor = new TestSurvivor(UUID.randomUUID(), game);
        game.joinGame(survivor);
        game.start(TrialStartTypeEnum.ADMIN);
        var testItemOne = game.createItemOfType(TestItemCoreOne.class, RarityEnum.COMMON);
        var startItemEvent = new ItemInteractionEventImpl(survivor, testItemOne);
        game.runEvent(startItemEvent);
        Assertions.assertEquals(1, TestGameComponentCore.getStartItemCounter());
    }
}
