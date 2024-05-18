package dev.gyongyosi.dbm.api.interfaces.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.Event;

public interface GameFinishedEvent extends Event {
    boolean isForceful();
}
