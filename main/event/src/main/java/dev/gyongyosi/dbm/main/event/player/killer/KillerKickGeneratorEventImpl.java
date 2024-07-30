package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerKickGeneratorEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class KillerKickGeneratorEventImpl extends CancellablePlayerEventImpl implements KillerKickGeneratorEvent {
    private final Generator generator;

    public KillerKickGeneratorEventImpl(Killer killer, Generator generator) {
        super(killer);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }
}
