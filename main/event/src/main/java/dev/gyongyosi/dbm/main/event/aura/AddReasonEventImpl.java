package dev.gyongyosi.dbm.main.event.aura;

import dev.gyongyosi.dbm.api.event.aura.AddReasonEvent;
import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.event.CancellableEventImpl;

public class AddReasonEventImpl extends CancellableEventImpl implements AddReasonEvent {
    private final Aura aura;
    private final AuraReason auraReason;
    private final DbmPlayer player;
    private final WorldObject<WorldObjectCore> worldObject;
    private final Hook hook;


    public AddReasonEventImpl(Aura aura, AuraReason auraReason, DbmPlayer player) {
        super(auraReason.getDbmPlayer().orElseThrow().getTrial());
        this.aura = aura;
        this.auraReason = auraReason;
        this.player = player;
        this.worldObject = null;
        this.hook = null;
    }

    public AddReasonEventImpl(Aura aura, AuraReason auraReason, WorldObject<WorldObjectCore> worldObject) {
        super(auraReason.getDbmPlayer().orElseThrow().getTrial());
        this.aura = aura;
        this.auraReason = auraReason;
        this.player = null;
        this.worldObject = worldObject;
        this.hook = null;
    }

    public AddReasonEventImpl(Aura aura, AuraReason auraReason, Hook hook) {
        super(auraReason.getDbmPlayer().orElseThrow().getTrial());
        this.aura = aura;
        this.auraReason = auraReason;
        this.player = null;
        this.worldObject = null;
        this.hook = hook;
    }

    @Override
    public Aura getAura() {
        return aura;
    }

    @Override
    public AuraReason getAuraReason() {
        return auraReason;
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return player;
    }

    @Override
    public WorldObject<WorldObjectCore> getWorldObject() {
        return worldObject;
    }

    @Override
    public Hook getHook() {
        return hook;
    }
}
