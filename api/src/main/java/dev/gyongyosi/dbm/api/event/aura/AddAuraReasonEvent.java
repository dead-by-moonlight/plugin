package dev.gyongyosi.dbm.api.event.aura;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;

public interface AddAuraReasonEvent extends Event, Cancellable {
    default DbmPlayer getWatcher() {
        return getAuraReason().getDbmPlayer().orElseThrow();
    }

    Aura getAura();

    AuraReason getAuraReason();

    DbmPlayer getPlayer();

    WorldObjectCore getWorldObject();

    Hook getHook();

    default boolean isPlayer() {
        return getPlayer() != null;
    }

    default boolean isWorldObject() {
        return getWorldObject() != null;
    }
}
