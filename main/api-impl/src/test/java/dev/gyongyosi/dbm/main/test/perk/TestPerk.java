package dev.gyongyosi.dbm.main.test.perk;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;

public class TestPerk implements PerkCore {

    private int healthCounter = 0;
    private int obsessionMoveCounter = 0;
    private int notObsessionMoveCounter = 0;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void healthChanged(HealthStateChangedEvent e) {
        healthCounter++;
    }

    @EventHandler
    @EventFilter(target = TargetEnum.OBSESSION)
    public void onMove(PlayerMoveEvent e) {
        obsessionMoveCounter++;
    }

    @EventHandler
    @EventFilter(target = TargetEnum.NOT_OBSESSION)
    public void onMoveOther(PlayerMoveEvent e) {
        notObsessionMoveCounter++;
    }

    public int getHealthCounter() {
        return healthCounter;
    }

    public int getObsessionMoveCounter() {
        return obsessionMoveCounter;
    }

    public int getNotObsessionMoveCounter() {
        return notObsessionMoveCounter;
    }
}
