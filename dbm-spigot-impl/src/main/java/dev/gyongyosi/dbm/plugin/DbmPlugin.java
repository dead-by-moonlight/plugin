package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.game.worldobject.Chest;
import dev.gyongyosi.dbm.main.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.game.worldobject.Hatch;
import dev.gyongyosi.dbm.main.game.worldobject.Totem;
import dev.gyongyosi.dbm.plugin.command.CommandManager;
import dev.gyongyosi.dbm.plugin.event.CreatorEventHandlers;
import dev.gyongyosi.dbm.plugin.event.KillerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.PlayerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.SurvivorEventHandlers;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageFileImpl;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.ApiHelper;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import dev.gyongyosi.dbm.plugin.util.SpigotBlockCoordinate;
import dev.gyongyosi.dbm.plugin.util.SpigotWorldObjectRecord;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.java.JavaPluginLoader;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DbmPlugin extends JavaPlugin {

    private final List<SpigotGame> gameList = new ArrayList<>();
    private final List<CreationSession> creationSessionList = new ArrayList<>();

    public DbmPlugin()
    {
        super();
    }

    protected DbmPlugin(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file)
    {
        super(loader, description, dataFolder, file);
    }

    @Override
    public void onLoad() {
        ConfigurationSerialization.registerClass(SpigotBlockCoordinate.class);
        ConfigurationSerialization.registerClass(SpigotWorldObjectRecord.class);
    }

    @Override
    public void onEnable() {
        /*if (!Bukkit.getPluginManager().isPluginEnabled("ProtocolLib")) {
            getLogger().severe("*** ProtocolLib is not installed or not enabled. ***");
            getLogger().severe("*** Dead by Moonlight will be disabled. ***");
            this.setEnabled(false);
            return;
        }*/
        ComponentOwner o = ApiHelper.getComponentOwner(this);
        try {
            DeadByMoonlightAPI.addWorldObject(o, Generator.class);
            DeadByMoonlightAPI.addWorldObject(o, Chest.class);
            DeadByMoonlightAPI.addWorldObject(o, Hatch.class);
            DeadByMoonlightAPI.addWorldObject(o, Totem.class);
        } catch (ConstructorException e) {
            throw new RuntimeException(e);
        }
        langInit();
        getServer().getPluginManager().registerEvents(new PlayerEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new SurvivorEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new KillerEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new CreatorEventHandlers(this), this);
        /*YamlConfiguration config = Bukkit.getServer().spigot().getConfig();
        if (config.getInt("world-settings.default.entity-tracking-range.players") < 128){
            getLogger().warning("Please increase Default player tracking distance to 128 or above in your spigot.yml file in order to see Auras normally. (entity-tracking-range.players = 128)");
        }*/
        CommandManager manager = new CommandManager(this);
        getCommand("dbm").setExecutor(manager);
        getCommand("dbm").setTabCompleter(manager);
        ArenaLoader.initialize(this);
        ArenaLoader.getArenaNames().forEach(this::addGame);
    }

    private void langInit() {
        LanguageHelper.createAndLoadConfig(this);
        LanguageHelper.updateTextsYaml(this, "english.yml");
        LanguageFile lf = new LanguageFileImpl(this, "english");
        LanguageManager.addLanguageFile(lf);
    }

    private void addGame(String arenaName){
        SpigotGame g = new SpigotGame(this, ArenaLoader.getArenaConfiguration(arenaName));
        gameList.add(g);
    }

    public void reload() {
        // TODO
    }

    public void removeGame(String arenaName) {
        gameList.stream().filter(g -> g.getArenaName().equals(arenaName)).forEach(g -> g.end(true));
        gameList.removeIf(g -> g.getArenaName().equals(arenaName));
    }

    public Optional<SpigotGame> getGame(String arenaName) {
        for (SpigotGame g : gameList) {
            if (g.getArenaName().equals(arenaName))
                return Optional.of(g);
        }
        return Optional.empty();
    }

    public Optional<SpigotGame> getGame(UUID uuid) {
        for (SpigotGame g : gameList) {
            for (Survivor s : g.getSurvivors()) {
                if (s.getId().equals(uuid))
                    return Optional.of(g);
            }
            if (g.getKiller().isPresent() && g.getKiller().get().getId().equals(uuid))
                return Optional.of(g);
        }
        return Optional.empty();
    }

    public List<SpigotGame> getGameList() {
        return new ArrayList<>(gameList);
    }

    public void joinCreationSession(Player player, String arenaName) {
        Optional<CreationSession> optional = getCreationSession(arenaName);
        optional.ifPresentOrElse(creationSession -> creationSession.joinSession(player), () -> createAndJoinCreationSession(player, arenaName));
    }

    public Optional<CreationSession> getCreationSession(String arenaName) {
        return creationSessionList.stream().filter(x -> x.getArenaName().equals(arenaName)).findFirst();
    }

    public Optional<CreationSession> getCreationSession(UUID uuid) {
        return creationSessionList.stream().filter(x -> x.isPlayerEditing(uuid)).findFirst();
    }

    public List<CreationSession> getCreationSessionList() {
        return new ArrayList<>(creationSessionList);
    }

    private void createAndJoinCreationSession(Player player, String arenaName) {
        CreationSession c = new CreationSession(this, player, arenaName);
        creationSessionList.add(c);
    }

    public void refreshCreationSessions() {
        List<CreationSession> emptySessions = creationSessionList.stream().filter(x -> x.getUuids().size() == 0).toList();
        emptySessions.stream()
                .map(CreationSession::getArenaName)
                .filter(ArenaLoader::isArenaLoaded)
                .forEach(this::addGame);
        creationSessionList.removeAll(emptySessions);
    }

    public boolean deleteArena(Player p, String name) {
        if (PermissionManager.hasCreatorPermissions(p)) {
            Optional<CreationSession> arenaSession = getCreationSession(name);
            if (arenaSession.isEmpty()) {
                return ArenaLoader.deleteArena(name);
            }
        }
        return false;
    }
}
