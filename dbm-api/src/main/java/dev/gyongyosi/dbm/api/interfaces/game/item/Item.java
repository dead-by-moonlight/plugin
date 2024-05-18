package dev.gyongyosi.dbm.api.interfaces.game.item;

import dev.gyongyosi.dbm.api.config.ItemConfig;

public interface Item<T extends ItemCore> {
    T getCore();

    double getDurability();

    default boolean isUsable() {
        return getDurability() > 0;
    }

    ItemConfig getConfig();
}
