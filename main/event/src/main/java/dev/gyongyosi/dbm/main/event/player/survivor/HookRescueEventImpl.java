package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.HookRescueEvent;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class HookRescueEventImpl extends PlayerEventImpl implements HookRescueEvent {
    private final Survivor rescuer;

    public HookRescueEventImpl(Survivor survivor, Survivor rescuer) {
        super(survivor);
        this.rescuer = rescuer;
    }

    @Override
    public Survivor getRescuer() {
        return rescuer;
    }
}
