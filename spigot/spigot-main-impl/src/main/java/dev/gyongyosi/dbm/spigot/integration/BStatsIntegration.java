package dev.gyongyosi.dbm.spigot.integration;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;

public class BStatsIntegration {

    private BStatsIntegration() {}

    public static void initBStats(DbmPlugin plugin) {
        var m = new Metrics(plugin, 7933);
        m.addCustomChart(new SimplePie("api_version", () -> DeadByMoonlightApi.getApiInstance().getApiVersion().toString()));
    }
}
