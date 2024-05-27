package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class StartWorldObjectInteractionEventImpl extends CancellablePlayerEventImpl implements StartWorldObjectInteractionEvent {
    private final WorldObject<?> worldObject;

    public StartWorldObjectInteractionEventImpl(DbmPlayer dbmPlayer, WorldObject<?> worldObject) {
        super(dbmPlayer);
        this.worldObject = worldObject;
    }

    @Override
    public WorldObject<?> getWorldObject() {
        return worldObject;
    }

    @Override
    public void setCancelled(boolean isCancelled) {
        if (isCancelled)
            super.setCancelled(true);
    }
}
