package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.InteractionType;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class StartWorldObjectInteractionEventImpl extends CancellablePlayerEventImpl implements StartWorldObjectInteractionEvent {
    private final WorldObject<?> worldObject;
    private final InteractionType type;

    public StartWorldObjectInteractionEventImpl(DbmPlayer dbmPlayer, WorldObject<?> worldObject, InteractionType type) {
        super(dbmPlayer);
        this.worldObject = worldObject;
        this.type = type;
    }

    @Override
    public WorldObject<?> getWorldObject() {
        return worldObject;
    }

    @Override
    public InteractionType getType() {
        return type;
    }

    @Override
    public void setCancelled(boolean isCancelled) {
        if (isCancelled)
            super.setCancelled(true);
    }
}
