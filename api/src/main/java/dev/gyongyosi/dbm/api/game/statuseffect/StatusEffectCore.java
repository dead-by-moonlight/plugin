package dev.gyongyosi.dbm.api.game.statuseffect;

import dev.gyongyosi.dbm.api.game.ComponentCore;

public interface StatusEffectCore extends ComponentCore {
    default void turnedOn(long delay) {}
    default void turnedOff() {}

    default boolean canDecreaseTime() {
        return true;
    }
}
