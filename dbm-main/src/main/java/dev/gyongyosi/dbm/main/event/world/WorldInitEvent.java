package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.Event;

public class WorldInitEvent extends Event implements dev.gyongyosi.dbm.api.interfaces.event.world.WorldInitEvent {
    public WorldInitEvent(Game game) {
        super(game);
    }
}
