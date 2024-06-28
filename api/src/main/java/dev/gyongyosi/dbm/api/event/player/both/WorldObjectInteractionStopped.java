package dev.gyongyosi.dbm.api.event.player.both;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;

public interface WorldObjectInteractionStopped extends PlayerEvent {
    WorldObject<WorldObjectCore> getWorldObject();
}
