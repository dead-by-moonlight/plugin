package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;

public interface Chest extends WorldObjectCore {
    /**
     * Checks if the Chest has been opened.
     *
     * @return True if an Item has already been generated in this Chest, false otherwise.
     */
    boolean isOpen();

    /**
     * Overwrites the Item in the Chest with the provided Item.
     *
     * @param item The Item that will override the one in the Chest.
     * @return The previous item, or null if it was empty.
     */
    Item<ItemCore> addItem(Item<ItemCore> item);

    /**
     * Gets the Item that is in this Chest.
     *
     * @return The Item this Chest holds, or null if it is empty.
     */
    Item<ItemCore> getItem();

    /**
     * Removes and returns the Item in the Chest.
     *
     * @return The previous item, or null if it was empty.
     */
    default Item<ItemCore> removeItem() {
        return addItem(null);
    }
}
