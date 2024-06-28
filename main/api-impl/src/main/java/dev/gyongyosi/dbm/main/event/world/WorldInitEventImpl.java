package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.WorldInitEvent;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class WorldInitEventImpl extends EventImpl implements WorldInitEvent {
    public WorldInitEventImpl(Game game) {
        super(game);
    }
}
