package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetChestSearchSpeedEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetChestSearchSpeedEventImpl extends ModifiablePlayerEventImpl implements GetChestSearchSpeedEvent {
    private final WorldObject<Chest> chest;

    public GetChestSearchSpeedEventImpl(Survivor survivor, WorldObject<Chest> chest) {
        super(survivor, 1);
        this.chest = chest;
    }

    @Override
    public WorldObject<Chest> getChest() {
        return chest;
    }
}
