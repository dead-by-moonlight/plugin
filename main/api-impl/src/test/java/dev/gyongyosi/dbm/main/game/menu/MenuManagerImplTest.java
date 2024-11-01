package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.game.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.SingleThreadApi;
import dev.gyongyosi.dbm.main.test.TestPerkCache;
import dev.gyongyosi.dbm.main.test.TestSurvivor;
import dev.gyongyosi.dbm.main.test.TestTrial;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.function.Consumer;

class MenuManagerImplTest {

    private static int counter = 0;

    private static final Consumer<DbmPlayer> exit = dbmPlayer -> counter++;

    @BeforeEach
    void setUp() {
        counter = 0;
        try {
            var f = ApiHolder.class.getDeclaredField("deadByMoonlightApi");
            f.setAccessible(true);
            f.set(null, new SingleThreadApi(null, new TestPerkCache()));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testMenuManager() {
        TestTrial game = new TestTrial();
        TestSurvivor survivor = new TestSurvivor(UUID.randomUUID(), game);
        var testProcess = new MenuProcessImpl(new MenuImpl(MenuSizeEnum.ROW.getSize(), "test"), MenuManagerImplTest.exit);
        var testProcess2 = new MenuProcessImpl(new MenuImpl(MenuSizeEnum.ROW.getSize(), "test2"), MenuManagerImplTest.exit);
        var testProcess3 = new MenuProcessImpl(new MenuImpl(MenuSizeEnum.ROW.getSize(), "test3"), MenuManagerImplTest.exit);
        survivor.getMenuManager().addProcess(testProcess);
        survivor.getMenuManager().addProcess(testProcess2);
        survivor.getMenuManager().addProcess(testProcess3);
        Assertions.assertEquals(0, counter);
        survivor.getMenuManager().removeProcess(testProcess);
        Assertions.assertEquals(0, counter);
        survivor.getMenuManager().removeProcess(testProcess2);
        Assertions.assertEquals(0, counter);
        survivor.getMenuManager().removeAllProcesses();
        Assertions.assertEquals(1, counter);
    }
}
