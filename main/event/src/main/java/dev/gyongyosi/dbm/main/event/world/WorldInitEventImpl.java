package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.WorldInitEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class WorldInitEventImpl extends EventImpl implements WorldInitEvent {
    public WorldInitEventImpl(Trial trial) {
        super(trial);
    }
}
