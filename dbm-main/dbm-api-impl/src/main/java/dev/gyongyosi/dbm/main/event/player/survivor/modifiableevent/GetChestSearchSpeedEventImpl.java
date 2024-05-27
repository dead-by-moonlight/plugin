package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetChestSearchSpeedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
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
