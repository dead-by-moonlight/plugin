package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.main.game.player.PerkCache;

public class SingleThreadApi extends AbstractApi {
    public SingleThreadApi(Version apiVersion, PerkCache perkCache) {
        super(apiVersion, perkCache, false);
    }
}
