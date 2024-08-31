package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.main.test.TestKiller;
import dev.gyongyosi.dbm.main.test.TestTrial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class ModifiablePlayerEventTestImpl {

    @Test
    void addTest() {
        TestTrial game = new TestTrial();
        ModifiablePlayerEventImpl event = new ModifiablePlayerEventImpl(new TestKiller(UUID.randomUUID(), game), 2);
        event.addOperation(MathOperationEnum.ADD, 4.5);
        Assertions.assertEquals(6.5, event.calculateResult());
    }

    @Test
    void subtractTest() {
        TestTrial game = new TestTrial();
        ModifiablePlayerEventImpl event = new ModifiablePlayerEventImpl(new TestKiller(UUID.randomUUID(), game), 2);
        event.addOperation(MathOperationEnum.SUBTRACT, 3);
        Assertions.assertEquals(-1, event.calculateResult());
    }

    @Test
    void multiplyTest() {
        TestTrial game = new TestTrial();
        ModifiablePlayerEventImpl event = new ModifiablePlayerEventImpl(new TestKiller(UUID.randomUUID(), game), 2);
        event.addOperation(MathOperationEnum.MULTIPLY, 4);
        Assertions.assertEquals(8, event.calculateResult());
    }

    @Test
    void divideTest() {
        TestTrial game = new TestTrial();
        ModifiablePlayerEventImpl event = new ModifiablePlayerEventImpl(new TestKiller(UUID.randomUUID(), game), 2);
        event.addOperation(MathOperationEnum.DIVIDE, 4);
        Assertions.assertEquals(0.5, event.calculateResult());
    }

    @Test
    void combineTest() {
        TestTrial game = new TestTrial();
        ModifiablePlayerEventImpl event = new ModifiablePlayerEventImpl(new TestKiller(UUID.randomUUID(), game), 2);
        event.addOperation(MathOperationEnum.ADD, 4.5);
        event.addOperation(MathOperationEnum.MULTIPLY, 3);
        event.addOperation(MathOperationEnum.DIVIDE, 2);
        event.addOperation(MathOperationEnum.SUBTRACT, 1);
        Assertions.assertEquals(6.5, event.calculateResult());
    }
}
