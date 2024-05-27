package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.ItemAboutToBreakEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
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
