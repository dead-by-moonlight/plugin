package dev.gyongyosi.dbm.api.interfaces;

import dev.gyongyosi.dbm.api.interfaces.event.Event;

public interface Game {
    void announce(String message);
    void runEvent(Event event);
    boolean getIsInProgress();
    boolean isFull();
    Arena getArena();
}
