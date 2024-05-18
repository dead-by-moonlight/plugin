package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class SkillCheckReasonBuilder extends ReasonBuilder {

    private boolean struggling = false;
    private boolean healing = false;
    private boolean repairing = false;

    public SkillCheckReasonBuilder withStruggling(boolean struggling) {
        this.struggling = struggling;
        return this;
    }

    public SkillCheckReasonBuilder withHealing(boolean healing) {
        this.healing = healing;
        return this;
    }

    public SkillCheckReasonBuilder withRepairing(boolean repairing) {
        this.repairing = repairing;
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withDbmPlayer(DbmPlayer dbmPlayer) {
        super.withDbmPlayer(dbmPlayer);
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withWorldObject(WorldObjectCore worldObjectCore) {
        super.withWorldObject(worldObjectCore);
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withPerk(PerkCore perkCore) {
        super.withPerk(perkCore);
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withGameComponent(GameComponentCore gameComponentCore) {
        super.withGameComponent(gameComponentCore);
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withItem(Item item) {
        super.withItem(item);
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withBlock(BlockCoordinate blockCoordinate) {
        super.withBlock(blockCoordinate);
        return this;
    }

    @Override
    public SkillCheckReasonBuilder withStatusEffect(StatusEffect statusEffect) {
        super.withStatusEffect(statusEffect);
        return this;
    }

    boolean isStruggling() {
        return struggling;
    }

    boolean isHealing() {
        return healing;
    }

    boolean isRepairing() {
        return repairing;
    }

    @Override
    public SkillCheckReason build() {
        return new SkillCheckReason(this);
    }
}
