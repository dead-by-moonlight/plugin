package dev.gyongyosi.dbm.spigot.game.scoreboard;

import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.scoreboard.TeamTypeEnum;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

abstract class SpigotTeam {
    public static final String SCOREBOARD_TITLE = "§f\uD83C\uDF14 §6§lDead by Moonlight§r§f \uD83C\uDF16";

    private final Scoreboard scoreboard;
    protected final TrialImpl trial;
    private final TeamTypeEnum type;
    private final Team team;
    private final List<String> teamEntries = new ArrayList<>();
    private Objective objective;
    private final List<UUID> playerIds = new ArrayList<>();

    SpigotTeam(TrialImpl trial, TeamTypeEnum type) {
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.trial = trial;
        this.type = type;
        this.team = scoreboard.registerNewTeam(trial.getArenaName() + type.getTag());
        this.team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
    }

    protected final Objective createObjective() {
        if (this.objective != null)
            objective.unregister();
        this.objective = scoreboard.registerNewObjective(trial.getArenaName() + type.getTag(), Criteria.DUMMY, SCOREBOARD_TITLE, RenderType.INTEGER);
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        return objective;
    }

    public void setPlayers(List<UUID> playerIds) {
        this.playerIds.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard()));
        this.playerIds.clear();
        this.playerIds.addAll(playerIds);
        this.playerIds.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> p.setScoreboard(scoreboard));
        updateObjectives();
    }

    public void setTeamEntries(List<String> entries) {
        teamEntries.forEach(team::removeEntry);
        teamEntries.clear();
        entries.forEach(team::addEntry);
        teamEntries.addAll(entries);
    }

    public abstract void updateObjectives();
}
