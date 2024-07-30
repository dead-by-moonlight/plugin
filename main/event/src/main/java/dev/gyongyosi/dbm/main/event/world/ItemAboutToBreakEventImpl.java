package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.ItemAboutToBreakEvent;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.main.event.CancellableEventImpl;

public class ItemAboutToBreakEventImpl extends CancellableEventImpl implements ItemAboutToBreakEvent {
    private final Item<? extends ItemCore> item;

    public ItemAboutToBreakEventImpl(Game game, Item<? extends ItemCore> item) {
        super(game);
        this.item = item;
    }

    @Override
    public Item<ItemCore> getItem() {
        return (Item<ItemCore>) item;
    }
}
