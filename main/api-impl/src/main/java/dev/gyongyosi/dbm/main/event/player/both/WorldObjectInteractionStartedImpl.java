package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.event.player.both.WorldObjectInteractionStarted;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class WorldObjectInteractionStartedImpl extends PlayerEventImpl implements WorldObjectInteractionStarted {
    private final WorldObject<WorldObjectCore> worldObject;
    private final InteractionType interactionType;

    @SuppressWarnings("unchecked")
    public WorldObjectInteractionStartedImpl(DbmPlayer dbmPlayer, WorldObject<? extends WorldObjectCore> worldObject, InteractionType interactionType) {
        super(dbmPlayer);
        this.worldObject = (WorldObject<WorldObjectCore>) worldObject;
        this.interactionType = interactionType;
    }

    @Override
    public WorldObject<WorldObjectCore> getWorldObject() {
        return worldObject;
    }

    @Override
    public InteractionType getInteractionType() {
        return interactionType;
    }
}
