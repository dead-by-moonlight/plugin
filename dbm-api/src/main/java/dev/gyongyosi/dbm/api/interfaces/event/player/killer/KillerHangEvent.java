package dev.gyongyosi.dbm.api.interfaces.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;

public interface KillerHangEvent extends PlayerEvent {
    Survivor getSurvivor();

    Hook getHook();
}
