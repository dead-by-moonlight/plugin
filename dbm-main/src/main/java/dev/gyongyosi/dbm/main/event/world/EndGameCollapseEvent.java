package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

/**
 * Called when the End Game Collapse starts.
 */
public final class EndGameCollapseEvent extends EventImpl {
    public EndGameCollapseEvent(Game game) {
        super(game);
    }
}
