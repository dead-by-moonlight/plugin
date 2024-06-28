package dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.game.player.Survivor;

public interface GetHealSpeedEvent extends ConspicuousEvent, Modifiable {
    Survivor getHealed();

    default boolean isSelfHeal() {
        return getDbmPlayer().equals(getHealed());
    }
}
