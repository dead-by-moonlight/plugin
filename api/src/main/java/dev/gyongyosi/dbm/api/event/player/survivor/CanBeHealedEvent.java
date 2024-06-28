package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;

public interface CanBeHealedEvent extends PlayerEvent, Cancellable {
    Survivor getHealer();

    default boolean isSelfHeal() {
        return getDbmPlayer().equals(getHealer());
    }
}
