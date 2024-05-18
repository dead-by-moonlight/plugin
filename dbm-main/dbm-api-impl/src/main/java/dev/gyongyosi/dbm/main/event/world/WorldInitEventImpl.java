package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.WorldInitEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class WorldInitEventImpl extends EventImpl implements WorldInitEvent {
    public WorldInitEventImpl(Game game) {
        super(game);
    }
}
