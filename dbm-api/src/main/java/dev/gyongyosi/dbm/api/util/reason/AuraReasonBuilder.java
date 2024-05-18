package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class AuraReasonBuilder extends ReasonBuilder {
    private boolean visibility = true;
    private boolean onGround = false;
    private boolean counter = false;
    private boolean onHook = false;

    public AuraReasonBuilder withVisibility(boolean visibility) {
        this.visibility = visibility;
        return this;
    }

    public AuraReasonBuilder withOnGround(boolean onGround) {
        this.onGround = onGround;
        return this;
    }

    public AuraReasonBuilder withOnHook(boolean onHook) {
        this.onHook = onHook;
        return this;
    }

    public AuraReasonBuilder withCounter(boolean counter) {
        this.counter = counter;
        return this;
    }

    @Override
    public AuraReasonBuilder withDbmPlayer(DbmPlayer dbmPlayer) {
        super.withDbmPlayer(dbmPlayer);
        return this;
    }

    @Override
    public AuraReasonBuilder withWorldObject(WorldObjectCore worldObjectCore) {
        super.withWorldObject(worldObjectCore);
        return this;
    }

    @Override
    public AuraReasonBuilder withPerk(PerkCore perkCore) {
        super.withPerk(perkCore);
        return this;
    }

    @Override
    public AuraReasonBuilder withGameComponent(GameComponentCore gameComponentCore) {
        super.withGameComponent(gameComponentCore);
        return this;
    }

    @Override
    public AuraReasonBuilder withItem(Item item) {
        super.withItem(item);
        return this;
    }

    @Override
    public AuraReasonBuilder withBlock(BlockCoordinate blockCoordinate) {
        super.withBlock(blockCoordinate);
        return this;
    }

    @Override
    public AuraReasonBuilder withStatusEffect(StatusEffect statusEffect) {
        super.withStatusEffect(statusEffect);
        return this;
    }

    boolean isVisible() {
        return visibility;
    }

    boolean isOnGround() {
        return onGround;
    }

    boolean isCounter() {
        return counter;
    }

    boolean isOnHook() {
        return onHook;
    }

    @Override
    public AuraReason build() {
        if (getDbmPlayer() == null)
            throw new IllegalStateException("AuraReasonBuilder must have a DbmPlayer who can see the Aura.");
        return new AuraReason(this);
    }


}
