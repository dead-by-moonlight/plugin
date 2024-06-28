package dev.gyongyosi.dbm.api.event;

import dev.gyongyosi.dbm.api.game.Game;

public interface Event {
    Game getGame();

    long getId();
}
