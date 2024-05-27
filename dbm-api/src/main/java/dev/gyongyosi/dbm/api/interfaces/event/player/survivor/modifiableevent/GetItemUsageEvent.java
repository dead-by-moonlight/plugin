package dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.event.item.NotItemDepleting;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;

public interface GetItemUsageEvent extends PlayerEvent, Modifiable, NotItemDepleting {
    Event getEvent();

    Item<ItemCore> getItem();
}
