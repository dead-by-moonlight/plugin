package dev.gyongyosi.dbm.api.util.reason;

import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.Objects;
import java.util.Optional;

public class Reason {
    private final DbmPlayer dbmPlayer;
    private final WorldObjectCore worldObjectCore;
    private final PerkCore perkCore;
    private final GameComponentCore gameComponentCore;
    private final Item item;
    private final BlockCoordinate blockCoordinate;
    private final StatusEffect statusEffect;

    Reason(ReasonBuilder builder) {
        this.dbmPlayer = builder.getDbmPlayer();
        this.worldObjectCore = builder.getWorldObject();
        this.perkCore = builder.getPerk();
        this.gameComponentCore = builder.getGameComponent();
        this.item = builder.getItem();
        this.blockCoordinate = builder.getBlock();
        this.statusEffect = builder.getStatusEffect();
    }

    public Optional<DbmPlayer> getDbmPlayer() {
        return Optional.ofNullable(dbmPlayer);
    }

    public Optional<PerkCore> getPerk() {
        return Optional.ofNullable(perkCore);
    }

    public Optional<WorldObjectCore> getWorldObject() {
        return Optional.ofNullable(worldObjectCore);
    }

    public Optional<GameComponentCore> getGameComponent() {
        return Optional.ofNullable(gameComponentCore);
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reason reason)) return false;
        return Objects.equals(getDbmPlayer(), reason.getDbmPlayer()) && Objects.equals(getWorldObject(), reason.getWorldObject()) && Objects.equals(getPerk(), reason.getPerk()) && Objects.equals(getGameComponent(), reason.getGameComponent()) && Objects.equals(getItem(), reason.getItem()) && Objects.equals(getBlockCoordinate(), reason.getBlockCoordinate()) && Objects.equals(getStatusEffect(), reason.getStatusEffect());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDbmPlayer(), getWorldObject(), getPerk(), getGameComponent(), getItem(), getBlockCoordinate(), getStatusEffect());
    }
}
