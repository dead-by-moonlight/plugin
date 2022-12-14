package dev.gyongyosi.dbm.business.event.world;

import dev.gyongyosi.dbm.api.interfaces.Game;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.worldobject.Generator;
import dev.gyongyosi.dbm.business.event.EventImpl;

import java.util.Set;

public class GeneratorCompletedEvent extends EventImpl {

    private final Set<Survivor> repairing;

    private final Generator generator;

    public GeneratorCompletedEvent(Game game, Generator generator) {
        super(game);
        this.generator = generator;
    }
}
