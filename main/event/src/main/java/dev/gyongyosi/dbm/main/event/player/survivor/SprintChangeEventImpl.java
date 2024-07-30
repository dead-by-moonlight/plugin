package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.SprintChangeEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class SprintChangeEventImpl extends PlayerEventImpl implements SprintChangeEvent {
    private final boolean sprintingNow;

    public SprintChangeEventImpl(DbmPlayer dbmPlayer, boolean sprintingNow) {
        super(dbmPlayer);
        this.sprintingNow = sprintingNow;
    }

    @Override
    public boolean isSprintingNow() {
        return sprintingNow;
    }
}
