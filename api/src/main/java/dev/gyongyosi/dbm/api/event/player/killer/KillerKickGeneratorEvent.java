package dev.gyongyosi.dbm.api.event.player.killer;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;

public interface KillerKickGeneratorEvent extends PlayerEvent, Cancellable {
    Generator getGenerator();
}
