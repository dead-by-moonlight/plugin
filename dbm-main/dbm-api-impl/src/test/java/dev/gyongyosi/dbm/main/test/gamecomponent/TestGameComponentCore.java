package dev.gyongyosi.dbm.main.test.gamecomponent;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.ItemInteraction;
import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;

public class TestGameComponentCore implements GameComponentCore {

    private static int startItemCounter = 0;

    public static int getStartItemCounter() {
        return startItemCounter;
    }

    public static void resetStartItemCounter() {
        startItemCounter = 0;
    }

    @EventHandler
    public void startInteract(ItemInteraction e) {
        startItemCounter++;
        if (e.getItem() == null)
            throw new NullPointerException();
    }
}
