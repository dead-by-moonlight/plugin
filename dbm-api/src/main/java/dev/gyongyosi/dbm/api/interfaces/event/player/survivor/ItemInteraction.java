package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;

public interface ItemInteraction extends PlayerEvent, Cancellable {
    Item<ItemCore> getItem();
}
