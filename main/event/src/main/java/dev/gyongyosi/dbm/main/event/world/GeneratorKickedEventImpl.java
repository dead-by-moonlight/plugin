package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.GeneratorKickedEvent;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class GeneratorKickedEventImpl extends EventImpl implements GeneratorKickedEvent {
    private final Generator generator;

    public GeneratorKickedEventImpl(Game game, Generator generator) {
        super(game);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }
}
