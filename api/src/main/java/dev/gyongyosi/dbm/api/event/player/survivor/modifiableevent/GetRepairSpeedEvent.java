package dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;

public interface GetRepairSpeedEvent extends ConspicuousEvent, Modifiable {
    Generator getGenerator();

    boolean getPlayersDebuff();

    void setPlayersDebuff(boolean playersDebuff);
}
