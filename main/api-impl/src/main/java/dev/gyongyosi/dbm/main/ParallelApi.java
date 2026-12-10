package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.main.game.player.PerkCache;

public class ParallelApi extends AbstractApi {
    public ParallelApi(Version apiVersion, PerkCache perkCache) {
        super(apiVersion, perkCache, true);
    }
}
