package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.ProtectionHitEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

import java.util.LinkedHashSet;
import java.util.Set;

public class ProtectionHitEventImpl extends CancellablePlayerEventImpl implements ProtectionHitEvent {
    private final Set<Survivor> protectedSurvivor = new LinkedHashSet<>();

    public ProtectionHitEventImpl(Survivor survivor, Set<Survivor> protectedSurvivor) {
        super(survivor);
        this.protectedSurvivor.addAll(protectedSurvivor);
    }

    @Override
    public Set<Survivor> getProctectedSurvivorSet() {
        return new LinkedHashSet<>(protectedSurvivor);
    }
}
