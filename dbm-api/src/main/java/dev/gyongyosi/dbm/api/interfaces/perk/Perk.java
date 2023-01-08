package dev.gyongyosi.dbm.api.interfaces.perk;

import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;

import java.util.Set;

public interface Perk {
    Set<DbmPlayerTypeEnum> canUse();
    default void setupPerk() {}
    DbmPlayer getPlayer();
    void setPlayer(DbmPlayer dbmPlayer);
    void destroy();
    void setConfiguration(PerkConfig perkConfig);
}
