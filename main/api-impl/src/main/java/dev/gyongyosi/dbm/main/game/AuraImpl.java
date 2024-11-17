package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.event.aura.AddAuraReasonEvent;
import dev.gyongyosi.dbm.api.event.aura.AddReasonEvent;
import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.event.aura.AddAuraReasonEventImpl;
import dev.gyongyosi.dbm.main.event.aura.AddReasonEventImpl;
import dev.gyongyosi.dbm.main.event.player.both.modifiableevent.GetPlayerAuraVisibilityRemovalDelayEventImpl;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;

import java.util.*;

public abstract class AuraImpl implements Aura {
    private final Map<UUID, AuraReason> auraRecordMap = new HashMap<>();
    private final Map<DbmPlayer, List<AuraReason>> playerMap = new HashMap<>();

    private final Set<DbmPlayer> playersWhoCanSeeSet = new HashSet<>();
    private final DbmPlayer ownerPlayer;
    private final WorldObject<WorldObjectCore> ownerObject;
    private final Hook ownerHook;
    private final UUID uuid = UUID.randomUUID();

    protected AuraImpl(DbmPlayer owner) {
        this.ownerPlayer = owner;
        this.ownerObject = null;
        this.ownerHook = null;
    }

    @SuppressWarnings("unchecked")
    protected AuraImpl(WorldObjectImpl<?> owner) {
        this.ownerPlayer = null;
        this.ownerObject = (WorldObject<WorldObjectCore>) owner;
        this.ownerHook = null;
    }

    protected AuraImpl(HookImpl owner) {
        this.ownerPlayer = null;
        this.ownerObject = null;
        this.ownerHook = owner;
    }

    @Override
    public Optional<UUID> setVisibility(AuraReason reason) {
        UUID id = UUID.randomUUID();

        DbmPlayer player = reason.getDbmPlayer().orElseThrow();
        List<AuraReason> list = playerMap.get(player);
        if (list == null)
            list = new ArrayList<>();

        AddAuraReasonEvent event;
        if (ownerPlayer != null)
            event = new AddAuraReasonEventImpl(this, reason, ownerPlayer);
        else if (ownerObject != null)
            event = new AddAuraReasonEventImpl(this, reason, ownerObject.getCore());
        else if (ownerHook != null)
            event = new AddAuraReasonEventImpl(this, reason, ownerHook);
        else
            throw new IllegalStateException("Nothing owns this Aura.");

        player.getTrial().runEvent(event);

        AddReasonEvent event2;
        if (ownerPlayer != null)
            event2 = new AddReasonEventImpl(this, reason, ownerPlayer);
        else if (ownerObject != null)
            event2 = new AddReasonEventImpl(this, reason, ownerObject);
        else if (ownerHook != null)
            event2 = new AddReasonEventImpl(this, reason, ownerHook);
        else
            throw new IllegalStateException("Nothing owns this Aura.");

        player.getTrial().runEvent(event2);

        if (event.isCancelled())
            return Optional.empty();

        list.add(reason);
        playerMap.put(player, list);
        auraRecordMap.put(id, reason);

        updatePlayerVisibility(player);

        return Optional.of(id);
    }

    @Override
    public void removeVisibility(UUID uuid) {
        AuraReason reason = auraRecordMap.get(uuid);
        if (reason == null)
            return;
        DbmPlayer player = reason.getDbmPlayer().orElseThrow();
        if (ownerPlayer != null) {
            long delay = 0;
            if (ownerPlayer.getTrial().getInProgress()) {
                GetPlayerAuraVisibilityRemovalDelayEventImpl e = new GetPlayerAuraVisibilityRemovalDelayEventImpl(ownerPlayer, player);
                ownerPlayer.getTrial().runEvent(e);
                delay = Math.round(e.calculateResult());
            }
            if (delay == 0) {
                removeReason(uuid, player);
            } else {
                var t = ownerPlayer.getTrial().createToggleable(delay);
                t.addRunnable(ToggleableEventTypeEnum.OFF, () -> removeReason(uuid, player));
                t.on();
            }
        } else {
            removeReason(uuid, player);
        }
    }

    public void removePlayer(DbmPlayer player) {
        playerMap.remove(player);
        updatePlayerVisibility(player);
    }

    private void removeReason(UUID uuid, DbmPlayer player) {
        var reason = auraRecordMap.remove(uuid);
        List<AuraReason> list = playerMap.get(player);
        list.remove(reason);
        playerMap.put(player, list);

        updatePlayerVisibility(player);
    }

    private void updatePlayerVisibility(DbmPlayer player) {
        if (isSeenBy(player)) {
            playersWhoCanSeeSet.add(player);
            showAuraToPlayer(player);
        } else {
            playersWhoCanSeeSet.remove(player);
            hideAuraFromPlayer(player);
        }
    }

    /**
     * Gets who can see this Aura.
     *
     * @return A list containing every player who can see this Aura.
     */
    public List<DbmPlayer> getPlayers() {
        return new ArrayList<>(playersWhoCanSeeSet);
    }

    /**
     * Calculates if the specified player can see this Aura.
     *
     * @param player The player who might see the Aura.
     * @return True if the player can see the Aura, otherwise false.
     */
    public boolean isSeenBy(DbmPlayer player) {
        List<AuraReason> list = playerMap.get(player);
        if (list == null)
            return false;
        List<AuraReason> positive = new ArrayList<>(list.stream().filter(a -> !a.isCounter()).toList());
        List<AuraReason> counter = list.stream().filter(AuraReason::isCounter).toList();
        for (AuraReason r : counter) {
            positive.removeAll(positive.stream().filter(r::isCounterOf).toList());
        }

        return !positive.isEmpty() && positive.stream().allMatch(AuraReason::isVisibility);
    }

    void clear() {
        playerMap.clear();
        playersWhoCanSeeSet.clear();
        auraRecordMap.clear();
    }

    protected abstract void showAuraToPlayer(DbmPlayer player);

    protected abstract void hideAuraFromPlayer(DbmPlayer player);

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuraImpl auraImpl)) return false;
        return Objects.equals(uuid, auraImpl.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}
