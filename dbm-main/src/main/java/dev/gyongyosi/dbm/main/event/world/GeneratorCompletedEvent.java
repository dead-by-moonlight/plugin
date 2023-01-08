package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.main.event.EventImpl;

import java.util.HashSet;
import java.util.Set;

public class GeneratorCompletedEvent extends EventImpl {

    private final Set<Survivor> repairing;

    private final Generator generator;

    public GeneratorCompletedEvent(Game game, Generator generator) {
        super(game);
        this.generator = generator;
        repairing = new HashSet<>(generator.getSurvivors());
    }
}
