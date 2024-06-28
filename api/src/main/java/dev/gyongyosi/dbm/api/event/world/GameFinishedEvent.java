package dev.gyongyosi.dbm.api.event.world;

import dev.gyongyosi.dbm.api.event.Event;

public interface GameFinishedEvent extends Event {
    boolean isForceful();
}
