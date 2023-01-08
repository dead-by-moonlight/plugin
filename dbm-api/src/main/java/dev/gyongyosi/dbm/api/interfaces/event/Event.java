package dev.gyongyosi.dbm.api.interfaces.event;

import dev.gyongyosi.dbm.api.interfaces.game.Game;

public interface Event {
    Game getGame();
    long getId();
    boolean isCancelled();
    void setCancelled(boolean isCancelled);
}
