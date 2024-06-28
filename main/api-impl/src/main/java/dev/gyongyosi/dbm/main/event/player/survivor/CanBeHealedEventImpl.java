package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.CanBeHealedEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class CanBeHealedEventImpl extends CancellablePlayerEventImpl implements CanBeHealedEvent {
    private final Survivor healer;

    public CanBeHealedEventImpl(Survivor survivor, Survivor healer) {
        super(survivor);
        this.healer = healer;
    }

    @Override
    public Survivor getHealer() {
        return healer;
    }
}
