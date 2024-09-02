package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class WorldInitEventImpl extends EventImpl implements WorldInitEvent {
    public WorldInitEventImpl(Trial trial) {
        super(trial);
    }
}
