package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.ItemInteraction;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class ItemInteractionImpl extends CancellablePlayerEventImpl implements ItemInteraction {
    private final Item<? extends ItemCore> item;

    public ItemInteractionImpl(DbmPlayer dbmPlayer, Item<? extends ItemCore> item) {
        super(dbmPlayer);
        this.item = item;
    }

    @Override
    public Item<ItemCore> getItem() {
        return (Item<ItemCore>) item;
    }
}
