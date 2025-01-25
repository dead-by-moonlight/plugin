package dev.gyongyosi.dbm.spigot.game.scoreboard;

import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.scoreboard.TeamTypeEnum;

class SurvivorTeam extends InGameTeam {
    SurvivorTeam(TrialImpl trial) {
        super(trial, TeamTypeEnum.SURVIVOR);
    }

}
