package dev.gyongyosi.dbm.api.perk;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;

import java.util.Set;

public interface Perk {
    Set<DbmPlayerTypeEnum> canUse();
    default void setupPerk() {}
    DbmPlayer getPlayer();
    void setPlayer(DbmPlayer dbmPlayer);
    void destroy();
}
