package dev.gyongyosi.dbm.business.event.world;

import dev.gyongyosi.dbm.api.interfaces.Game;
import dev.gyongyosi.dbm.business.event.EventImpl;

/**
 * Called when the End Game Collapse starts.
 */
public final class EndGameCollapseEvent extends EventImpl {
    public EndGameCollapseEvent(Game game) {
        super(game);
    }
}
