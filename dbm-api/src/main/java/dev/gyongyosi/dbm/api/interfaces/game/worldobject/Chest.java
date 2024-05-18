package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;

public interface Chest extends WorldObjectCore {
    /**
     * Checks if the Chest is open.
     *
     * @return True if another Survivor is using this Chest.
     */
    boolean isOpen();

    /**
     * Overwrites the Item in the Chest with the provided Item.
     *
     * @param item The Item that will override the one in the Chest.
     * @return The previous item, or null if it was empty.
     */
    Item addItem(Item<? extends ItemCore> item);

    /**
     * Gets the Item that is in this Chest.
     *
     * @return The Item this Chest holds, or null if it is empty.
     */
    Item getItem();

    /**
     * Removes and returns the Item in the Chest.
     *
     * @return The previous item, or null if it was empty.
     */
    Item removeItem();

    /**
     * Checks if the Chest can be searched.
     *
     * @return True if an Item was not generated in this Chest yet.
     */
    boolean getCanBeSearched();
}
