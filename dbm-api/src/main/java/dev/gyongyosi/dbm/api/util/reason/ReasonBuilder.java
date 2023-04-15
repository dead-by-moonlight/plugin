package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public class ReasonBuilder {
    private DbmPlayer dbmPlayer;
    private WorldObject worldObject;
    private Perk perk;
    private GameComponent gameComponent;
    private Item item;
    private BlockCoordinate block;
    private StatusEffect statusEffect;

    public ReasonBuilder withDbmPlayer(DbmPlayer dbmPlayer) {
        this.dbmPlayer = dbmPlayer;
        return this;
    }

    /**
     * Sets the World Object field to the parameter. Also sets the block field to null.
     * @param worldObject The World Object which caused the stun.
     * @return The StunReasonBuilder for further modifications.
     */
    public ReasonBuilder withWorldObject(WorldObject worldObject) {
        this.worldObject = worldObject;
        this.block = null;
        return this;
    }

    public ReasonBuilder withPerk(Perk perk) {
        this.perk = perk;
        return this;
    }

    public ReasonBuilder withGameComponent(GameComponent gameComponent) {
        this.gameComponent = gameComponent;
        return this;
    }

    public ReasonBuilder withItem(Item item) {
        this.item = item;
        return this;
    }

    /**
     * Sets the BlockCoordinate field to the parameter. Also sets the WorldObject field to null.
     * @param blockCoordinate The BlockCoordinate which caused the stun.
     * @return The StunReasonBuilder for further modifications.
     */
    public ReasonBuilder withBlock(BlockCoordinate blockCoordinate) {
        this.block = blockCoordinate;
        this.worldObject = null;
        return this;
    }

    /**
     * Sets the Status Effect field to the parameter.
     * @param statusEffect The Status Effect which caused the stun.
     * @return The StunReasonBuilder for further modifications.
     */
    public ReasonBuilder withStatusEffect(StatusEffect statusEffect){
        this.statusEffect = statusEffect;
        return this;
    }

    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }

    public WorldObject getWorldObject() {
        return worldObject;
    }

    public void setWorldObject(WorldObject worldObject) {
        this.worldObject = worldObject;
    }

    public Perk getPerk() {
        return perk;
    }

    public void setPerk(Perk perk) {
        this.perk = perk;
    }

    public GameComponent getGameComponent() {
        return gameComponent;
    }

    public void setGameComponent(GameComponent gameComponent) {
        this.gameComponent = gameComponent;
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
     * @return The Stun Reason object.
     */
    public Reason build() {
        return new Reason(this);
    }
}
