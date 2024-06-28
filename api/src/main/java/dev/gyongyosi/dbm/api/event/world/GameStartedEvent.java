package dev.gyongyosi.dbm.api.event.world;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.GameStartTypeEnum;

public interface GameStartedEvent extends Event {
    GameStartTypeEnum getStartType();
}
