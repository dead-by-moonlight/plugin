package dev.gyongyosi.dbm.main.game.scoreboard;

import dev.gyongyosi.dbm.main.game.TrialImpl;

import java.util.List;
import java.util.UUID;

public interface ScoreboardManager {
    void updateObjectives();
    void initScoreboard(TrialImpl trial);
    void setScoreboard(TeamTypeEnum team, List<UUID> playerIds);
    void updateTeams(List<String> playerNames);
}
