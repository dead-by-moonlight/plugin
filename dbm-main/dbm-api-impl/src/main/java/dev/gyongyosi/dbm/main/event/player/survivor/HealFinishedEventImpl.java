package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.HealFinishedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

import java.util.Set;

public class HealFinishedEventImpl extends PlayerEventImpl implements HealFinishedEvent {
    private final Set<Survivor> healers;
    private final HealthStateEnum before;
    private final HealthStateEnum current;

    public HealFinishedEventImpl(Survivor survivor, Set<Survivor> healers, HealthStateEnum before, HealthStateEnum current) {
        super(survivor);
        this.healers = healers;
        this.before = before;
        this.current = current;
    }

    @Override
    public Set<Survivor> getHealers() {
        return healers;
    }

    @Override
    public HealthStateEnum getBeforeState() {
        return before;
    }

    @Override
    public HealthStateEnum getCurrentState() {
        return current;
    }
}
