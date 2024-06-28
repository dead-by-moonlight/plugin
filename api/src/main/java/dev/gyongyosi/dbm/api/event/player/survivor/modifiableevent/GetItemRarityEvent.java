package dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;

public interface GetItemRarityEvent extends PlayerEvent, Modifiable {
    RarityEnum getRarity();

    double getThreshold();
}
