package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.EndgameCollapseEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.main.event.EventImpl;

/**
 * Called when the End Game Collapse starts.
 */
public final class EndgameCollapseEventImpl extends EventImpl implements EndgameCollapseEvent {
    public EndgameCollapseEventImpl(Trial trial) {
        super(trial);
    }
}
