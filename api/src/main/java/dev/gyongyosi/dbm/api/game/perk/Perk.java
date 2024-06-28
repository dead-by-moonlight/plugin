package dev.gyongyosi.dbm.api.game.perk;

import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

public interface Perk<T extends PerkCore> {
    T getCore();

    DbmPlayer getDbmPlayer();

    PerkConfig getConfig();

    PerkItem getPerkItem();
}
