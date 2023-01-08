package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.config.ItemConfig;

public interface Item {
    boolean isBroken();
    void setConfiguration(ItemConfig itemConfig);
}
