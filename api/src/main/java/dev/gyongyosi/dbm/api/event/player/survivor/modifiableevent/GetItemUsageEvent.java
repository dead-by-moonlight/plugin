package dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.event.item.NotItemDepleting;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;

public interface GetItemUsageEvent extends PlayerEvent, Modifiable, NotItemDepleting {
    Event getEvent();

    Item<ItemCore> getItem();
}
