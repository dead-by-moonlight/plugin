package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.game.GameStartTypeEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.main.test.TestGame;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TimerTest {

    private int counter = 0;

    @Test
    void testCooldown() {
        counter = 0;
        GameImpl gameImpl = new TestGame();

        Toggleable test = gameImpl.createToggleable(5);
        int id = test.addRunnable(ToggleableEventTypeEnum.ON, this::increaseCounter);
        Assertions.assertEquals(0, counter);
        test.on();
        Assertions.assertEquals(1, counter);
        test.off();
        Assertions.assertEquals(1, counter);
        test.removeRunnable(id);
        test.on();
        Assertions.assertEquals(1, counter);
        id = test.addRunnable(ToggleableEventTypeEnum.OFF, this::increaseCounter);
        test.off();
        Assertions.assertEquals(2, counter);
        test.on();
        Assertions.assertEquals(2, counter);
        test.removeRunnable(id);
        test.off();
        Assertions.assertEquals(2, counter);
        id = test.addRunnable(ToggleableEventTypeEnum.TICK, this::increaseCounter);
        test.on();
        test.off();
        Assertions.assertEquals(2, counter);

        test.removeRunnable(id);
        test.addRunnable(ToggleableEventTypeEnum.OFF, this::increaseCounter);
        test.on();
        for (int i = 0; i < 5; i++) {
            gameImpl.toggleableTick();
        }
        Assertions.assertEquals(3, counter);
        Assertions.assertFalse(test.isOn());

        test.on();
        for (int i = 0; i < 2; i++) {
            gameImpl.toggleableTick();
        }
        test.reset();
        for (int i = 0; i < 3; i++) {
            gameImpl.toggleableTick();
        }
        Assertions.assertEquals(3, counter);
        for (int i = 0; i < 2; i++) {
            gameImpl.toggleableTick();
        }
        Assertions.assertEquals(4, counter);
    }

    @Test
    void testTimer() {
        counter = 0;
        int tick = 5;
        GameImpl gameImpl = new TestGame();
        Toggleable test = gameImpl.createToggleableTimer(0, tick);

        int id = test.addRunnable(ToggleableEventTypeEnum.ON, this::increaseCounter);
        Assertions.assertEquals(0, counter);
        test.on();
        Assertions.assertEquals(1, counter);
        test.off();
        Assertions.assertEquals(1, counter);
        test.removeRunnable(id);
        test.on();
        Assertions.assertEquals(1, counter);

        id = test.addRunnable(ToggleableEventTypeEnum.OFF, this::increaseCounter);
        test.off();
        Assertions.assertEquals(2, counter);
        test.on();
        Assertions.assertEquals(2, counter);
        test.removeRunnable(id);
        test.off();
        Assertions.assertEquals(2, counter);

        id = test.addRunnable(ToggleableEventTypeEnum.TICK, this::increaseCounter);
        test.on();
        test.off();
        Assertions.assertEquals(2, counter);
        test.on();
        gameImpl.start(GameStartTypeEnum.ADMIN);
        gameImpl.toggleableTick();
        Assertions.assertEquals(3, counter);
        for (int i = 0; i < tick - 1; i++) {
            gameImpl.toggleableTick();
            Assertions.assertEquals(3, counter);
        }
        gameImpl.toggleableTick();
        Assertions.assertEquals(4, counter);
        gameImpl.toggleableTick();
        Assertions.assertEquals(4, counter);
        test.off();
        for (int i = 0; i < tick; i++) {
            gameImpl.toggleableTick();
            Assertions.assertEquals(4, counter);
        }
        gameImpl.toggleableTick();
        Assertions.assertEquals(4, counter);
        test.removeRunnable(id);
        test.on();
        for (int i = 0; i <= tick; i++) {
            gameImpl.toggleableTick();
            Assertions.assertEquals(4, counter);
        }
        test.off();
        Assertions.assertEquals(4, counter);
    }

    private void increaseCounter() {
        counter++;
    }
}