package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.Event;

/**
 * Called when the End Game Collapse starts.
 */
public final class EndGameCollapseEvent extends Event {
    public EndGameCollapseEvent(Game game) {
        super(game);
    }
}
