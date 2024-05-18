package dev.gyongyosi.dbm.api.interfaces.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;

import java.util.Set;

public interface GeneratorCompletedEvent extends Event {
    WorldObject<Generator> getGenerator();

    Set<Survivor> getRepairing();
}
