package dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.util.RarityEnum;

public interface GetItemRarityEvent extends PlayerEvent, Modifiable {
    RarityEnum getRarity();
    double getThreshold();
}
