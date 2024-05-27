package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.ChestOpenedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class ChestOpenedEventImpl extends PlayerEventImpl implements ChestOpenedEvent {
    private final WorldObject<Chest> chest;

    public ChestOpenedEventImpl(Survivor survivor, WorldObject<Chest> chest) {
        super(survivor);
        this.chest = chest;
    }

    @Override
    public WorldObject<Chest> getChest() {
        return chest;
    }
}
