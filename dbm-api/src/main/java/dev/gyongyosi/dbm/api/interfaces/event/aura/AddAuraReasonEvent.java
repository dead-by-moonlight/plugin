package dev.gyongyosi.dbm.api.interfaces.event.aura;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.Aura;
import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.util.reason.AuraReason;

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
