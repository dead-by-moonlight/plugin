package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;

public interface SafeHookRescueEvent extends PlayerEvent {
    Survivor getRescuer();
}
