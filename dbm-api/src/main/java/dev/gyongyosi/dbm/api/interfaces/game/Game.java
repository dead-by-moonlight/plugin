package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.*;
import dev.gyongyosi.dbm.api.util.reason.SkillCheckReason;
import dev.gyongyosi.dbm.api.util.skillcheck.SkillCheckSpeedEnum;

import java.util.*;
import java.util.stream.Collectors;

public interface Game {
    void announce(Message message);
    void announce(String message);

    void runEvent(Event event);

    boolean getInProgress();

    boolean getExitGatesPowered();

    Set<Survivor> getSurvivors();

    default Set<Survivor> getSurvivorsWithState(HealthStateEnum... states) {
        var stateSet = EnumSet.noneOf(HealthStateEnum.class);
        stateSet.addAll(Arrays.asList(states));
        return getSurvivors().stream().filter(s -> stateSet.contains(s.getHealth().getState())).collect(Collectors.toSet());
    }

    Optional<Killer> getKiller();

    int getMaxPlayerAmount();

    Arena getArena();

    boolean isEndgame();

    void startEndgame();

    boolean isVaultBlocked(BlockCoordinate blockCoordinate);
    void blockVault(BlockCoordinate blockCoordinate, int duration);
    void unblockVault(BlockCoordinate blockCoordinate);

    Optional<SkillCheck> createSkillCheck(Survivor survivor, SkillCheckReason reason, int goodSize, SkillCheckSpeedEnum speed);

    SoundSource createSoundSource(SoundEffectTypeEnum type, List<DbmPlayer> audibleFor, Position position, double range, double maxVolume, long interval);

    boolean updateObjective(String objectiveName, int value);

    default boolean isFull() {
        return getMaxPlayerAmount() == getPlayerCount();
    }

    Toggleable createToggleable(long delay);
    Toggleable createToggleableTimer(long delay, long tick);
    void removeToggleable(Toggleable toggleable);

    <T extends ItemCore> Item<T> createItemOfType(Class<T> itemCore, RarityEnum rarity);
    <T extends ItemCore> Optional<Item<T>> createRandomItemOfType(Class<T> itemCore, Survivor survivor);
    Optional<Item<ItemCore>> createRandomItem(Survivor survivor);
    Optional<RarityEnum> getRarityForSurvivor(Survivor survivor);

    default Optional<SkillCheck> createSkillCheck(Survivor survivor, SkillCheckReason reason) {
        return createSkillCheck(survivor, reason, 2, SkillCheckSpeedEnum.NORMAL);
    }

    default int getPlayerCount() {
        if (getKiller().isPresent())
            return getSurvivors().size() + 1;
        else
            return getSurvivors().size();
    }

    default boolean contains(UUID uuid) {
        if (getSurvivors().stream().anyMatch(s -> s.getId().equals(uuid)))
            return true;
        var kOpt = getKiller();
        return kOpt.isPresent() && kOpt.get().getId().equals(uuid);
    }
}
