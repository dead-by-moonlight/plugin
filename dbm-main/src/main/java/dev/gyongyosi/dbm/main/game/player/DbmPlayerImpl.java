package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.Aura;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;

import java.util.*;
import java.util.stream.Collectors;

public abstract class DbmPlayerImpl implements DbmPlayer {

    private static final int MAX_PERKS = 4;
    private static final long JUMP_COOLDOWN = 10;
    private static final HashMap<UUID, ArrayList<Perk>> selectedPerks = new HashMap<>();
    private final Set<StatusEffect> statusEffectSet = new HashSet<>();

    private Set<PerkWrapper> perks = new HashSet<>();

    private final UUID uuid;
    private final Game game;
    private final Aura aura;

    private final PointManager pointManager;

    public DbmPlayerImpl(UUID uuid, Game game, Aura aura, Toggleable pointTimer) {
        this.uuid = uuid;
        this.game = game;
        this.aura = aura;
        this.pointManager = new PointManager(pointTimer, this);
    }

    @Override
    public final Game getGame() {
        return game;
    }

    @Override
    public final Aura getAura() {
        return aura;
    }

    @Override
    public final Set<Perk> getPerks() {
        return perks.stream().map(PerkWrapper::getPerk).collect(Collectors.toSet());
    }

    @Override
    public final UUID getId() {
        return uuid;
    }

    @Override
    public final Set<StatusEffect> getStatusEffects() {
        return new HashSet<>(statusEffectSet);
    }

    @Override
    public void addPoints(PointCategoryEnum pointCategory, double amount, String reason, boolean instantlySay) {
        pointManager.addPoints(pointCategory, amount, reason, instantlySay);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DbmPlayerImpl dbmPlayer)) return false;
        return uuid.equals(dbmPlayer.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}
