package dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;

public interface GetChestSearchSpeedEvent extends PlayerEvent, Modifiable {
    WorldObject<Chest> getChest();
}
