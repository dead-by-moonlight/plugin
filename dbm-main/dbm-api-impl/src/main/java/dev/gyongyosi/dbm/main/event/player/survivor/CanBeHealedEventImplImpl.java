package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.CanBeHealedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class CanBeHealedEventImplImpl extends CancellablePlayerEventImpl implements CanBeHealedEvent {
    private final Survivor healer;

    public CanBeHealedEventImplImpl(Survivor survivor, Survivor healer) {
        super(survivor);
        this.healer = healer;
    }

    @Override
    public Survivor getHealer() {
        return healer;
    }
}
