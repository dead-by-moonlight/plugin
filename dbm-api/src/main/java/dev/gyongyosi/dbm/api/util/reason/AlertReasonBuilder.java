package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class AlertReasonBuilder extends ReasonBuilder {

    private boolean palletDrop = false;
    private boolean fastVault = false;
    private boolean skillCheckFail = false;
    private boolean generatorCompleted = false;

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

    public AlertReasonBuilder withGeneratorCompleted() {
        generatorCompleted = true;
        return this;
    }

    boolean isPalletDrop() {
        return palletDrop;
    }

    boolean isFastVault() {
        return fastVault;
    }

    boolean isSkillCheckFail() {
        return skillCheckFail;
    }

    boolean isGeneratorCompleted() {
        return generatorCompleted;
    }

    @Override
    public AlertReasonBuilder withDbmPlayer(DbmPlayer dbmPlayer) {
        super.withDbmPlayer(dbmPlayer);
        return this;
    }

    @Override
    public AlertReasonBuilder withWorldObject(WorldObjectCore worldObjectCore) {
        super.withWorldObject(worldObjectCore);
        return this;
    }

    @Override
    public AlertReasonBuilder withPerk(PerkCore perkCore) {
        super.withPerk(perkCore);
        return this;
    }

    @Override
    public AlertReasonBuilder withGameComponent(GameComponentCore gameComponentCore) {
        super.withGameComponent(gameComponentCore);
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
