package dev.gyongyosi.dbm.api.interfaces.event.player.both;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.InteractionType;

public interface StartWorldObjectInteractionEvent extends PlayerEvent, Cancellable {
    WorldObject getWorldObject();

    InteractionType getType();
}
