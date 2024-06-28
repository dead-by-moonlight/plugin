package dev.gyongyosi.dbm.api.event.world;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.item.NotItemDepleting;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;

public interface ItemAboutToBreakEvent extends Event, Cancellable, NotItemDepleting {
    Item<ItemCore> getItem();
}
