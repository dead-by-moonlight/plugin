package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.Optional;

public class Reason {
    private final DbmPlayer dbmPlayer;
    private final WorldObject worldObject;
    private final Perk perk;
    private final GameComponent gameComponent;
    private final Item item;
    private final BlockCoordinate blockCoordinate;
    private final StatusEffect statusEffect;

    Reason(ReasonBuilder builder){
        this.dbmPlayer = builder.getDbmPlayer();
        this.worldObject = builder.getWorldObject();
        this.perk = builder.getPerk();
        this.gameComponent = builder.getGameComponent();
        this.item = builder.getItem();
        this.blockCoordinate = builder.getBlock();
        this.statusEffect = builder.getStatusEffect();
    }

    public Optional<DbmPlayer> getDbmPlayer() {
        return Optional.ofNullable(dbmPlayer);
    }

    public Optional<Perk> getPerk()  {
        return Optional.ofNullable(perk);
    }

    public Optional<WorldObject> getWorldObject() {
        return Optional.ofNullable(worldObject);
    }

    public Optional<GameComponent> getGameComponent() {
        return Optional.ofNullable(gameComponent);
    }

    public Optional<Item> getItem() {
        return Optional.ofNullable(item);
    }

    public Optional<BlockCoordinate> getBlockCoordinate() {
        return Optional.ofNullable(blockCoordinate);
    }

    public Optional<StatusEffect> getStatusEffect() {
        return Optional.ofNullable(statusEffect);
    }
}
