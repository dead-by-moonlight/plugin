package dev.gyongyosi.dbm.main.onboarding.advisor;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

public class DbmPlayerAdvisorCreator {

    private DbmPlayerAdvisorCreator() {}

    public static DbmPlayerAdvisor createDbmPlayerAdvisor(DbmPlayer player, boolean enabled) {
        return enabled ? new EnabledDbmPlayerAdvisor(player) : new DisabledDbmPlayerAdvisor();
    }
}
