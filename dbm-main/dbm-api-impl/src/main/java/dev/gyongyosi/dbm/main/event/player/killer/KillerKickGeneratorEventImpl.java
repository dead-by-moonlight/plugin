package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.KillerKickGeneratorEvent;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;

public class KillerKickGeneratorEventImpl extends CancellablePlayerEventImpl implements KillerKickGeneratorEvent {
    private final Generator generator;

    public KillerKickGeneratorEventImpl(KillerImpl killerImpl, Generator generator) {
        super(killerImpl);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }
}
