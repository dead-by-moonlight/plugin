package dev.gyongyosi.dbm.api.event.player.killer;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.Survivor;

public interface KillerHangEvent extends PlayerEvent {
    Survivor getSurvivor();

    Hook getHook();
}
