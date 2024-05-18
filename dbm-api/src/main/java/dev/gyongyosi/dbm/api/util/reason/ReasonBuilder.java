package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class ReasonBuilder {
    private DbmPlayer dbmPlayer;
    private WorldObjectCore worldObjectCore;
    private PerkCore perkCore;
    private GameComponentCore gameComponentCore;
    private Item item;
    private BlockCoordinate block;
    private StatusEffect statusEffect;

    public ReasonBuilder withDbmPlayer(DbmPlayer dbmPlayer) {
        this.dbmPlayer = dbmPlayer;
        return this;
    }

    /**
     * Sets the World Object field to the parameter. Also sets the block field to null.
     *
     * @param worldObjectCore The World Object which caused the stun.
     * @return The StunReasonBuilder for further modifications.
     */
    public ReasonBuilder withWorldObject(WorldObjectCore worldObjectCore) {
        this.worldObjectCore = worldObjectCore;
        this.block = null;
        return this;
    }

    public ReasonBuilder withPerk(PerkCore perkCore) {
        this.perkCore = perkCore;
        return this;
    }

    public ReasonBuilder withGameComponent(GameComponentCore gameComponentCore) {
        this.gameComponentCore = gameComponentCore;
        return this;
    }

    public ReasonBuilder withItem(Item item) {
        this.item = item;
        return this;
    }

    /**
     * Sets the BlockCoordinate field to the parameter. Also sets the WorldObject field to null.
     *
     * @param blockCoordinate The BlockCoordinate which caused the stun.
     * @return The StunReasonBuilder for further modifications.
     */
    public ReasonBuilder withBlock(BlockCoordinate blockCoordinate) {
        this.block = blockCoordinate;
        this.worldObjectCore = null;
        return this;
    }

    /**
     * Sets the Status Effect field to the parameter.
     *
     * @param statusEffect The Status Effect which caused the stun.
     * @return The StunReasonBuilder for further modifications.
     */
    public ReasonBuilder withStatusEffect(StatusEffect statusEffect) {
        this.statusEffect = statusEffect;
        return this;
    }

    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }

    public WorldObjectCore getWorldObject() {
        return worldObjectCore;
    }

    public void setWorldObject(WorldObjectCore worldObjectCore) {
        this.worldObjectCore = worldObjectCore;
    }

    public PerkCore getPerk() {
        return perkCore;
    }

    public void setPerk(PerkCore perkCore) {
        this.perkCore = perkCore;
    }

    public GameComponentCore getGameComponent() {
        return gameComponentCore;
    }

    public void setGameComponent(GameComponentCore gameComponentCore) {
        this.gameComponentCore = gameComponentCore;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public BlockCoordinate getBlock() {
        return block;
    }

    public void setBlock(BlockCoordinate block) {
        this.block = block;
    }

    public StatusEffect getStatusEffect() {
        return statusEffect;
    }

    public void setStatusEffect(StatusEffect statusEffect) {
        this.statusEffect = statusEffect;
    }


    /**
     * Creates the Stun Reason object with the provided fields.
     *
     * @return The Stun Reason object.
     */
    public Reason build() {
        return new Reason(this);
    }
}
