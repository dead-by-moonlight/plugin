package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.SafeHookRescueEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class SafeHookRescueEventImpl extends PlayerEventImpl implements SafeHookRescueEvent {
    private final Survivor rescuer;

    public SafeHookRescueEventImpl(Survivor survivor, Survivor rescuer) {
        super(survivor);
        this.rescuer = rescuer;
    }

    @Override
    public Survivor getRescuer() {
        return rescuer;
    }
}
