package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class AlertReasonBuilder extends ReasonBuilder {

    private boolean palletDrop = false;
    private boolean fastVault = false;
    private boolean skillCheckFail = false;

    public AlertReasonBuilder withPalletDrop() {
        palletDrop = true;
        return this;
    }

    public AlertReasonBuilder withFastVault() {
        fastVault = true;
        return this;
    }

    public AlertReasonBuilder withSkillCheckFail() {
        skillCheckFail = true;
        return this;
    }

    public boolean isPalletDrop() {
        return palletDrop;
    }

    public boolean isFastVault() {
        return fastVault;
    }

    public boolean isSkillCheckFail() {
        return skillCheckFail;
    }


    @Override
    public AlertReasonBuilder withDbmPlayer(DbmPlayer dbmPlayer) {
        super.withDbmPlayer(dbmPlayer);
        return this;
    }

    @Override
    public AlertReasonBuilder withWorldObject(WorldObject worldObject) {
        super.withWorldObject(worldObject);
        return this;
    }

    @Override
    public AlertReasonBuilder withPerk(Perk perk) {
        super.withPerk(perk);
        return this;
    }

    @Override
    public AlertReasonBuilder withGameComponent(GameComponent gameComponent) {
        super.withGameComponent(gameComponent);
        return this;
    }

    @Override
    public AlertReasonBuilder withItem(Item item) {
        super.withItem(item);
        return this;
    }

    @Override
    public AlertReasonBuilder withBlock(BlockCoordinate blockCoordinate) {
        super.withBlock(blockCoordinate);
        return this;
    }

    @Override
    public AlertReasonBuilder withStatusEffect(StatusEffect statusEffect) {
        super.withStatusEffect(statusEffect);
        return this;
    }

    @Override
    public AlertReason build() {
        return new AlertReason(this);
    }
}
