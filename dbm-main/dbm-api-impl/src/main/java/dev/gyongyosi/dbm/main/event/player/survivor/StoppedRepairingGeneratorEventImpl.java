package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.StoppedRepairingGeneratorEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class StoppedRepairingGeneratorEventImpl extends PlayerEventImpl implements StoppedRepairingGeneratorEvent {

    private final Generator generator;

    public StoppedRepairingGeneratorEventImpl(Survivor survivor, Generator generator) {
        super(survivor);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }
}
