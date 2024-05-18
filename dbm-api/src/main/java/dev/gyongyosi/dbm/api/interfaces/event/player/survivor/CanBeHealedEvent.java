package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;

public interface CanBeHealedEvent extends PlayerEvent, Cancellable {
    Survivor getHealer();

    default boolean isSelfHeal() {
        return getDbmPlayer().equals(getHealer());
    }
}
