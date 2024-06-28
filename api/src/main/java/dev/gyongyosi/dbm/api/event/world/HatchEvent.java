package dev.gyongyosi.dbm.api.event.world;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;

public interface HatchEvent extends Event {
    WorldObject<Hatch> getWorldObject();
}
