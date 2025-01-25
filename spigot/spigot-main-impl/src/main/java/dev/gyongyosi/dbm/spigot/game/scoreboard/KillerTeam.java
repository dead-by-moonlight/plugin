package dev.gyongyosi.dbm.spigot.game.scoreboard;

import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.scoreboard.TeamTypeEnum;

class KillerTeam extends InGameTeam {
    KillerTeam(TrialImpl trial) {
        super(trial, TeamTypeEnum.KILLER);
    }

    @Override
    protected String getActivityString(Survivor s) {
        return "";
    }
}
