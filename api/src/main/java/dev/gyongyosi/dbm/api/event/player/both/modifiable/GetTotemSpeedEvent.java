package dev.gyongyosi.dbm.api.event.player.both.modifiable;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;

public interface GetTotemSpeedEvent extends ConspicuousEvent, Modifiable {

    WorldObject<Totem> getTotem();
    TotemActionTypeEnum getActionType();

    enum TotemActionTypeEnum {
        CLEANSE,
        BLESS,
        SNUFF
    }

}
