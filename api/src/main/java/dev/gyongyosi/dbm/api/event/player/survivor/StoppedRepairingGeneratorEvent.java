package dev.gyongyosi.dbm.api.event.player.survivor;

import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;

public interface StoppedRepairingGeneratorEvent extends PlayerEvent {
    Generator getGenerator();
}
