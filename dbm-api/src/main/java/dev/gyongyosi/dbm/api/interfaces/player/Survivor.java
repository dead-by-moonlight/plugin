package dev.gyongyosi.dbm.api.interfaces.player;

import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.util.SurvivorStateEnum;

import java.util.Optional;

public interface Survivor extends DbmPlayer{
    Optional<Item> getItem();
    boolean isHoldingItem();
    SurvivorStateEnum getState();
    void escape();
}
