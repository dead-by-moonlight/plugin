package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.ItemAboutToBreakEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.main.event.CancellableEventImpl;

public class ItemAboutToBreakEventImpl extends CancellableEventImpl implements ItemAboutToBreakEvent {
    private final Item<? extends ItemCore> item;

    public ItemAboutToBreakEventImpl(Trial trial, Item<? extends ItemCore> item) {
        super(trial);
        this.item = item;
    }

    @Override
    public Item<ItemCore> getItem() {
        return (Item<ItemCore>) item;
    }
}
