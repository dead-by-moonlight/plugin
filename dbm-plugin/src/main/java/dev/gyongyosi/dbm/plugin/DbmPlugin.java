package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.plugin.command.CommandManager;
import dev.gyongyosi.dbm.plugin.event.CreatorEventHandlers;
import dev.gyongyosi.dbm.plugin.event.KillerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.PlayerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.SurvivorEventHandlers;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class DbmPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        if (!Bukkit.getPluginManager().isPluginEnabled("ProtocolLib")) {
            getLogger().severe("*** ProtocolLib is not installed or not enabled. ***");
            getLogger().severe("*** Dead by Moonlight will be disabled. ***");
            this.setEnabled(false);
            return;
        }
        getServer().getPluginManager().registerEvents(new PlayerEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new SurvivorEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new KillerEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new CreatorEventHandlers(this), this);
        YamlConfiguration config = Bukkit.getServer().spigot().getConfig();
        if (config.getInt("world-settings.default.entity-tracking-range.players") < 128){
            getLogger().warning("Please increase Default player tracking distance to 128 or above in your spigot.yml file in order to see Auras normally. (entity-tracking-range.players = 128)");
        }
        CommandManager manager = new CommandManager(this);
        getCommand("dbm").setExecutor(manager);
        getCommand("dbm").setTabCompleter(manager);
    }

    public void reload() {

    }
}
