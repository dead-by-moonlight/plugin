package dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;

public interface GetHealSpeedEvent extends PlayerEvent, Modifiable {
    Survivor getHealed();

    default boolean isSelfHeal() {
        return getDbmPlayer().equals(getHealed());
    }
}
