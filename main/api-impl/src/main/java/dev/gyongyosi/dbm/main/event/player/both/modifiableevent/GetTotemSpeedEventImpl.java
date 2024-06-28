package dev.gyongyosi.dbm.main.event.player.both.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.both.modifiable.GetTotemSpeedEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetTotemSpeedEventImpl extends ModifiablePlayerEventImpl implements GetTotemSpeedEvent {
    private final WorldObject<Totem> totem;
    private final TotemActionTypeEnum actionType;

    public GetTotemSpeedEventImpl(DbmPlayer dbmPlayer, WorldObject<Totem> totem, TotemActionTypeEnum actionType) {
        super(dbmPlayer, 1);
        this.totem = totem;
        this.actionType = actionType;
    }

    @Override
    public WorldObject<Totem> getTotem() {
        return totem;
    }

    @Override
    public TotemActionTypeEnum getActionType() {
        return actionType;
    }

    @Override
    public DbmPlayer getConspicuousPlayer() {
        return getDbmPlayer();
    }
}
