package dev.gyongyosi.dbm.api.interfaces.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.util.GameStartTypeEnum;

public interface GameStartedEvent extends Event {
    GameStartTypeEnum getStartType();
}
