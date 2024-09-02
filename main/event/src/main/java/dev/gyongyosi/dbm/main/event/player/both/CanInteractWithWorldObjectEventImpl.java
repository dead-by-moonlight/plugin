package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.event.player.both.CanInteractWithWorldObjectEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class CanInteractWithWorldObjectEventImpl extends CancellablePlayerEventImpl implements CanInteractWithWorldObjectEvent {
    private final WorldObject<WorldObjectCore> worldObject;
    private final InteractionType type;

    public CanInteractWithWorldObjectEventImpl(DbmPlayer dbmPlayer, WorldObject<WorldObjectCore> worldObject, InteractionType type) {
        super(dbmPlayer);
        this.worldObject = worldObject;
        this.type = type;
    }

    @Override
    public WorldObject<WorldObjectCore> getWorldObject() {
        return worldObject;
    }

    @Override
    public InteractionType getType() {
        return type;
    }

    @Override
    public void setCancelled(boolean isCancelled) {
        if (isCancelled())
            super.setCancelled(true);
        else
            super.setCancelled(isCancelled);
    }
}
