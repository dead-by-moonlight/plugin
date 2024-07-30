package dev.gyongyosi.dbm.main.event.player.both;

import dev.gyongyosi.dbm.api.event.player.both.WorldObjectInteractionStopped;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class WorldObjectInteractionStoppedImpl extends PlayerEventImpl implements WorldObjectInteractionStopped {
    private final WorldObject<WorldObjectCore> worldObject;

    @SuppressWarnings("unchecked")
    public WorldObjectInteractionStoppedImpl(DbmPlayer dbmPlayer, WorldObject<? extends WorldObjectCore> worldObject) {
        super(dbmPlayer);
        this.worldObject = (WorldObject<WorldObjectCore>) worldObject;
    }

    @Override
    public WorldObject<WorldObjectCore> getWorldObject() {
        return worldObject;
    }
}
