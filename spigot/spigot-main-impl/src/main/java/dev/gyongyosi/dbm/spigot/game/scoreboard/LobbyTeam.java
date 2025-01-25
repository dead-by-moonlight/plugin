package dev.gyongyosi.dbm.spigot.game.scoreboard;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.scoreboard.TeamTypeEnum;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;

class LobbyTeam extends SpigotTeam {
    LobbyTeam(TrialImpl trial) {
        super(trial, TeamTypeEnum.LOBBY);
    }

    @Override
    public void updateObjectives() {
        final var objective = createObjective();
        int index = 0;
        final var players = trial.getSurvivors().stream()
                .sorted((p1, p2) -> p2.getDisplayName().compareTo(p1.getDisplayName()))
                .toList();
        for (var player : players) {
            objective.getScore("| " + player.getDisplayName() + " " + getReadyTag(((SurvivorImpl)player).getReady())).setScore(index++);
        }
        final var optK = trial.getKiller();
        if (optK.isPresent()) {
            var k = (KillerImpl) optK.get();
            if (!trial.getSurvivors().isEmpty())
                objective.getScore(" ").setScore(index++);
            objective.getScore("| " + k.getDisplayName() + " " + getReadyTag(k.getReady())).setScore(index++);
        }
        objective.getScore("  ").setScore(index++);
        objective.getScore("| " + LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_COUNTDOWN_SCOREBOARD) + ": §e" + trial.getRemainingCountdown()).setScore(index++);
        objective.getScore("| " + LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_SCOREBOARD_ARENANAME) + ": §9" + trial.getArenaName()).setScore(index++);
        objective.getScore("   ").setScore(index);
    }

    private String getReadyTag(boolean isReady) {
        if (isReady)
            return "§a[✔]";
        else
            return "§c[❌]";
    }
}
