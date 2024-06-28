package dev.gyongyosi.dbm.api.event.player.both;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;

public interface CanInteractWithWorldObjectEvent extends PlayerEvent, Cancellable {
    WorldObject getWorldObject();

    InteractionType getType();
}
