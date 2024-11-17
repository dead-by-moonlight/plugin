package dev.gyongyosi.dbm.main.event.aura;

import dev.gyongyosi.dbm.api.event.aura.AddAuraReasonEvent;
import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.event.CancellableEventImpl;

public class AddAuraReasonEventImpl extends CancellableEventImpl implements AddAuraReasonEvent {
    private final Aura aura;
    private final AuraReason auraReason;
    private final DbmPlayer player;
    private final WorldObjectCore worldObjectCore;
    private final Hook hook;


    public AddAuraReasonEventImpl(Aura aura, AuraReason auraReason, DbmPlayer player) {
        super(auraReason.getDbmPlayer().orElseThrow().getTrial());
        this.aura = aura;
        this.auraReason = auraReason;
        this.player = player;
        this.worldObjectCore = null;
        this.hook = null;
    }

    public AddAuraReasonEventImpl(Aura aura, AuraReason auraReason, WorldObjectCore worldObjectCore) {
        super(auraReason.getDbmPlayer().orElseThrow().getTrial());
        this.aura = aura;
        this.auraReason = auraReason;
        this.player = null;
        this.worldObjectCore = worldObjectCore;
        this.hook = null;
    }

    public AddAuraReasonEventImpl(Aura aura, AuraReason auraReason, Hook hook) {
        super(auraReason.getDbmPlayer().orElseThrow().getTrial());
        this.aura = aura;
        this.auraReason = auraReason;
        this.player = null;
        this.worldObjectCore = null;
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
    public WorldObjectCore getWorldObject() {
        return worldObjectCore;
    }

    @Override
    public Hook getHook() {
        return hook;
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return player;
    }
}
