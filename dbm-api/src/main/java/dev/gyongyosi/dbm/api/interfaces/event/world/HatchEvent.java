package dev.gyongyosi.dbm.api.interfaces.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;

public interface HatchEvent extends Event {
    WorldObject<Hatch> getWorldObject();
}
