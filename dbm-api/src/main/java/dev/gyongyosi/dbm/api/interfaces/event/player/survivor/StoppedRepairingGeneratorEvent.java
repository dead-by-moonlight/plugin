package dev.gyongyosi.dbm.api.interfaces.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.PlayerEvent;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;

public interface StoppedRepairingGeneratorEvent extends PlayerEvent {
    Generator getGenerator();
}
