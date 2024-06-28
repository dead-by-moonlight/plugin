package dev.gyongyosi.dbm.api.event.player.both;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;

public interface WorldObjectInteractionStarted extends PlayerEvent {
    WorldObject<WorldObjectCore> getWorldObject();
    InteractionType getInteractionType();
}
