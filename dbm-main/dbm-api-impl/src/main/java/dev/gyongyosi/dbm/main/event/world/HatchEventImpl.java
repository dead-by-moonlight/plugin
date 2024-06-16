package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.HatchEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class HatchEventImpl extends EventImpl implements HatchEvent {
    private final WorldObject<Hatch> hatch;

    public HatchEventImpl(Game game, WorldObject<Hatch> hatch) {
        super(game);
        this.hatch = hatch;
    }

    @Override
    public WorldObject<Hatch> getWorldObject() {
        return hatch;
    }
}
