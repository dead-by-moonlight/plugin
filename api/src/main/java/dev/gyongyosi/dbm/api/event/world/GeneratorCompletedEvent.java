package dev.gyongyosi.dbm.api.event.world;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;

import java.util.Set;

public interface GeneratorCompletedEvent extends Event {
    WorldObject<Generator> getGenerator();

    Set<Survivor> getRepairing();
}
