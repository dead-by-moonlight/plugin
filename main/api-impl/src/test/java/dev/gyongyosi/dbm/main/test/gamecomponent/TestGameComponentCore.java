package dev.gyongyosi.dbm.main.test.gamecomponent;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.survivor.ItemInteractionEvent;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;

public class TestGameComponentCore implements GameComponentCore {

    private static int startItemCounter = 0;

    public static int getStartItemCounter() {
        return startItemCounter;
    }

    public static void resetStartItemCounter() {
        startItemCounter = 0;
    }

    @EventHandler
    public void startInteract(ItemInteractionEvent e) {
        startItemCounter++;
        if (e.getItem() == null)
            throw new NullPointerException();
    }
}
