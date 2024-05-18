package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.GeneratorCompletedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.EventImpl;

import java.util.LinkedHashSet;
import java.util.Set;

public class GeneratorCompletedEventImpl extends EventImpl implements GeneratorCompletedEvent {

    private final Set<Survivor> repairing = new LinkedHashSet<>();

    private final WorldObject<Generator> generator;

    public GeneratorCompletedEventImpl(Game game, WorldObject<Generator> generator) {
        super(game);
        this.generator = generator;
        generator.getInteractingPlayers().forEach(p -> {
            if (p instanceof Survivor s)
                repairing.add(s);
        });
    }

    @Override
    public WorldObject<Generator> getGenerator() {
        return generator;
    }

    @Override
    public Set<Survivor> getRepairing() {
        return repairing;
    }
}
