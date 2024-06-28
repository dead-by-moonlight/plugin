package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.ItemInteractionEvent;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class ItemInteractionEventImpl extends CancellablePlayerEventImpl implements ItemInteractionEvent {
    private final Item<? extends ItemCore> item;

    public ItemInteractionEventImpl(DbmPlayer dbmPlayer, Item<? extends ItemCore> item) {
        super(dbmPlayer);
        this.item = item;
    }

    @Override
    public Item<ItemCore> getItem() {
        return (Item<ItemCore>) item;
    }
}
