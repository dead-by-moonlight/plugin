package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.EndGameCollapseEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

/**
 * Called when the End Game Collapse starts.
 */
public final class EndGameCollapseEventImplImpl extends EventImpl implements EndGameCollapseEvent {
    public EndGameCollapseEventImplImpl(Game game) {
        super(game);
    }
}
