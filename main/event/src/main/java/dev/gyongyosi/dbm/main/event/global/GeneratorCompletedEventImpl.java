package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.GeneratorCompletedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.EventImpl;

import java.util.LinkedHashSet;
import java.util.Set;

public class GeneratorCompletedEventImpl extends EventImpl implements GeneratorCompletedEvent {

    private final Set<Survivor> repairing = new LinkedHashSet<>();

    private final WorldObject<Generator> generator;

    public GeneratorCompletedEventImpl(Trial trial, WorldObject<Generator> generator) {
        super(trial);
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
