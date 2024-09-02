package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.GeneratorKickedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class GeneratorKickedEventImpl extends EventImpl implements GeneratorKickedEvent {
    private final Generator generator;

    public GeneratorKickedEventImpl(Trial trial, Generator generator) {
        super(trial);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }
}
