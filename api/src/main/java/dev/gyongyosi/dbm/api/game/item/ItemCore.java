package dev.gyongyosi.dbm.api.game.item;

import dev.gyongyosi.dbm.api.game.ComponentCore;

public interface ItemCore extends ComponentCore {
    default void interact() {
    }
}
