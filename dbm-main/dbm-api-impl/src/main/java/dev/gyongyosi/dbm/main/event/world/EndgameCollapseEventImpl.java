package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.EndgameCollapseEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

/**
 * Called when the End Game Collapse starts.
 */
public final class EndgameCollapseEventImpl extends EventImpl implements EndgameCollapseEvent {
    public EndgameCollapseEventImpl(Game game) {
        super(game);
    }
}
