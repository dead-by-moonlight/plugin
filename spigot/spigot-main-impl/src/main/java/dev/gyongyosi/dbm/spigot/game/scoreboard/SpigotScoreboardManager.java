package dev.gyongyosi.dbm.spigot.game.scoreboard;

import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.scoreboard.ScoreboardManager;
import dev.gyongyosi.dbm.main.game.scoreboard.TeamTypeEnum;
import org.bukkit.Bukkit;

import java.util.*;

public class SpigotScoreboardManager implements ScoreboardManager {
    private final Map<TeamTypeEnum, SpigotTeam> teams = new EnumMap<>(TeamTypeEnum.class);

    @Override
    public void initScoreboard(TrialImpl trial) {
        teams.put(TeamTypeEnum.LOBBY, new LobbyTeam(trial));
        teams.put(TeamTypeEnum.SURVIVOR, new SurvivorTeam(trial));
        teams.put(TeamTypeEnum.KILLER, new KillerTeam(trial));
    }

    @Override
    public void setScoreboard(TeamTypeEnum team, List<UUID> playerIds) {
        playerIds.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard()));
        teams.get(team).setPlayers(playerIds);
    }

    @Override
    public void updateObjectives() {
        teams.values().forEach(SpigotTeam::updateObjectives);
    }

    @Override
    public void updateTeams(List<String> playerNames) {
        teams.values().forEach(t -> t.setTeamEntries(playerNames));
    }
}
