package dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;

public interface GetRepairSpeedEvent extends PlayerEvent, Modifiable {
    Generator getGenerator();
    boolean getPlayersDebuff();
    void setPlayersDebuff(boolean playersDebuff);
}
