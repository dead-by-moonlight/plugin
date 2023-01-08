package dev.gyongyosi.dbm.main.timer;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.timer.ToggleableEventManager;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

public class TimerTest {

    private int counter = 0;

    @Test
    public void testCooldown() {
        counter = 0;
        Toggleable test = new ToggleableImpl(false);
        UUID uuid = ToggleableEventManager.addRunnable(test, TimerEventTypeEnum.ON, this::increaseCounter);
        Assertions.assertEquals(0, counter);
        test.on();
        Assertions.assertEquals(1, counter);
        test.off();
        Assertions.assertEquals(1, counter);
        ToggleableEventManager.removeRunnable(uuid);
        test.on();
        Assertions.assertEquals(1, counter);
        uuid = ToggleableEventManager.addRunnable(test, TimerEventTypeEnum.OFF, this::increaseCounter);
        test.off();
        Assertions.assertEquals(2, counter);
        test.on();
        Assertions.assertEquals(2, counter);
        ToggleableEventManager.removeRunnable(uuid);
        test.off();
        Assertions.assertEquals(2, counter);
        ToggleableEventManager.addRunnable(test, TimerEventTypeEnum.TICK, this::increaseCounter);
        test.on();
        test.off();
        Assertions.assertEquals(2, counter);
    }

    @Test
    public void testTimer() {
        counter = 0;
        Toggleable test = new ToggleableImpl(true);
        UUID uuid = ToggleableEventManager.addRunnable(test, TimerEventTypeEnum.ON, this::increaseCounter);
        Assertions.assertEquals(0, counter);
        test.on();
        Assertions.assertEquals(1, counter);
        test.off();
        Assertions.assertEquals(1, counter);
        ToggleableEventManager.removeRunnable(uuid);
        test.on();
        Assertions.assertEquals(1, counter);
        uuid = ToggleableEventManager.addRunnable(test, TimerEventTypeEnum.OFF, this::increaseCounter);
        test.off();
        Assertions.assertEquals(2, counter);
        test.on();
        Assertions.assertEquals(2, counter);
        ToggleableEventManager.removeRunnable(uuid);
        test.off();
        Assertions.assertEquals(2, counter);
        uuid = ToggleableEventManager.addRunnable(test, TimerEventTypeEnum.TICK, this::increaseCounter);
        test.on();
        test.off();
        Assertions.assertEquals(3, counter);
        ToggleableEventManager.removeRunnable(uuid);
        test.on();
        test.off();
        Assertions.assertEquals(3, counter);
    }

    private void increaseCounter() {
        counter++;
    }
}