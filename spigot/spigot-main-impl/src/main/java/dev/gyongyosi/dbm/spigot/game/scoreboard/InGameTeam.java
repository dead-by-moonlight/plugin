package dev.gyongyosi.dbm.spigot.game.scoreboard;

import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.scoreboard.TeamTypeEnum;
import dev.gyongyosi.dbm.spigot.game.player.SpigotHealth;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.Collections;

class InGameTeam extends SpigotTeam {
    protected InGameTeam(TrialImpl trial, TeamTypeEnum type) {
        super(trial, type);
    }


    @Override
    public void updateObjectives() {
        final var objective = createObjective();
        int index = 0;
        var list = new ArrayList<>(trial.getSurvivors());
        list.sort((s1, s2) -> s2.getDisplayName().compareTo(s1.getDisplayName()));
        for (var s : list) {
            objective.getScore(getObjectiveForSurvivor(s)).setScore(index++);
        }
        var optK = trial.getKiller();
        if (optK.isPresent()) {
            var k = optK.get();
            if (!trial.getSurvivors().isEmpty())
                objective.getScore(" ").setScore(index++);
            objective.getScore("| " + k.getDisplayName()).setScore(index++); // TODO
        }
        objective.getScore("  ").setScore(index++);
        var objectivesList = new ArrayList<>(trial.getObjectivesSet());
        Collections.sort(objectivesList);
        for (var e : objectivesList) {
            objective.getScore("| " + e).setScore(index++);
        }
    }

    private String getObjectiveForSurvivor(Survivor s) {
        String result = "|" + getActivityString(s) + (s.equals(s.getTrial().getObsession()) ? " \uD83D\uDD2A" : "") + getHealthStateColor(s.getHealth().getState())
                + (!s.getHealth().getState().isInGame() ? ChatColor.ITALIC.toString() : "") + " " + s.getDisplayName() + " "
                + ChatColor.GRAY + "[" + (s.getHealth().getState().isInGame() ? getHealthStateColor(s.getHealth().getState()) : "")
                + getHealthStateTag(s.getHealth().getState()) + ChatColor.GRAY + "]";

        if (s.getHealth().getHookStage() > 0 && s.getHealth().getHookStage() < 3) {
            result += " [";
            int hookStage = s.getHealth().getHookStage();
            if (hookStage == 1) {
                result += ChatColor.YELLOW;
            } else if (hookStage == 2) {
                result += ChatColor.RED;
            }
            result += s.getHealth().getHookStage() + ChatColor.GRAY.toString() + "]";
        }
        result += getHealthStateColor(s.getHealth().getState());
        switch (s.getHealth().getState()) {
            case DYING -> result += " " + s.getHealth().getBleedOutTimeLeft();
            case DEEP_WOUND -> result += " " + s.getHealth().getDeepWoundTimeLeft();
            case ON_HOOK -> result += " " + (SpigotHealth.SpigotHookManager.MAX_PROGRESS - ((SpigotHealth)s.getHealth()).getSacrificeProgress());
            default -> {
                // Do nothing
            }
        }
        return result;
    }

    protected String getActivityString(Survivor s) {
        String activity = ((SurvivorImpl)s).getActivity();
        return (activity != null ? " [" + activity + "]" : "");
    }

    private ChatColor getHealthStateColor(HealthStateEnum state) {
        switch (state) {
            case HEALTHY -> {
                return ChatColor.GREEN ;
            }
            case INJURED -> {
                return ChatColor.YELLOW;
            }
            case DEEP_WOUND -> {
                return ChatColor.LIGHT_PURPLE;
            }
            case DYING -> {
                return ChatColor.RED;
            }
            case ON_KILLER -> {
                return ChatColor.GRAY;
            }
            case ON_HOOK -> {
                return ChatColor.DARK_RED;
            }
            case ESCAPED -> {
                return ChatColor.DARK_GREEN;
            }
            case DEAD -> {
                return ChatColor.DARK_GRAY;
            }
            default -> throw new IllegalArgumentException("Unknown health state: " + state);
        }
    }

    private String getHealthStateTag(HealthStateEnum state) {
        switch (state) {
            case HEALTHY -> {
                return "♥";
            }
            case INJURED -> {
                return "♡";
            }
            case DEEP_WOUND -> {
                return "\uD83D\uDDE1";
            }
            case DYING -> {
                return "\uD83D\uDC94";
            }
            case ON_KILLER -> {
                return "\uD83C\uDF92";
            }
            case ON_HOOK -> {
                return "\uD83E\uDE9D";
            }
            case ESCAPED -> {
                return "\uD83D\uDC5F";
            }
            case DEAD -> {
                return "\uD83D\uDC80";
            }
            default -> throw new IllegalArgumentException("Unknown health state: " + state);
        }
    }
}
