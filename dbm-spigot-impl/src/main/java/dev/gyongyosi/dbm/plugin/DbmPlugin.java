package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;
import dev.gyongyosi.dbm.plugin.command.CommandManager;
import dev.gyongyosi.dbm.plugin.event.CreatorEventHandlers;
import dev.gyongyosi.dbm.plugin.event.KillerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.PlayerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.SurvivorEventHandlers;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.sign.Sign;
import dev.gyongyosi.dbm.plugin.sign.SignManager;
import dev.gyongyosi.dbm.plugin.util.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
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

    public static Material PALLET_MATERIAL = Material.OAK_FENCE_GATE;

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
        ConfigurationSerialization.registerClass(Sign.class);
    }

    @Override
    public void onEnable() {
        /*if (!Bukkit.getPluginManager().isPluginEnabled("ProtocolLib")) {
            getLogger().severe("*** ProtocolLib is not installed or not enabled. ***");
            getLogger().severe("*** Dead by Moonlight will be disabled. ***");
            this.setEnabled(false);
            return;
        }*/
        langInit();
        ComponentOwner o = DbmPluginHelper.getComponentOwner(this);
        DeadByMoonlightAPI.registerComponentOwner(o);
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
        SignManager.getInstance(this);
    }

    private void langInit() {
        LanguageHelper.createAndLoadConfig(this);
        LanguageHelper.updateTextsYaml(this, "english.yml");
    }

    private void addGame(String arenaName){
        SpigotGame g = new SpigotGame(this, ArenaLoader.getArenaConfiguration(arenaName));
        gameList.add(g);
    }

    public void reload() {
        // TODO
        SignManager.reset();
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

    public PerkWrapper createPerkWrapper(Class<?> perkClass, DbmPlayer player) {
        return new PerkWrapper(DeadByMoonlightAPI.getOwner(perkClass).orElseThrow(), (Perk) DeadByMoonlightAPI.instantiateObject(perkClass), player);
    }

    public Inventory makePerkList(boolean killer, int page){
        List<Pair<ComponentOwner,Perk>> perkList = DeadByMoonlightAPI.getPerks().stream()
                .map(c -> new Pair<ComponentOwner, Perk>(DeadByMoonlightAPI.getOwner(c).orElseThrow(), DeadByMoonlightAPI.instantiateObject(c)))
                .filter(p -> (killer && p.second().canUse().contains(DbmPlayerTypeEnum.KILLER)) || (!killer && p.second().canUse().contains(DbmPlayerTypeEnum.SURVIVOR)))
                .toList();

        Inventory inv = Bukkit.createInventory(null, (perkList.size() >= 27 ? 36 : 27), LanguageHelper.getString("core.players.perkList") + (perkList.size() >= 27 ? (" " + (page+1)) : ""));
        int currentSlot = 0;
        for (int i = 27 * page; i < perkList.size() && currentSlot < 27; i++) {
            Pair<ComponentOwner, Perk> p = perkList.get(i);
            PerkWrapper perkWrapper = new PerkWrapper(p.first(), p.second(), null);
            //if(p.isEnabled()){ TODO Enable/Disable
            inv.setItem(currentSlot++, ConvertUtil.getPerkItem(perkWrapper));
            //}
        }
        if (perkList.size() >= 27) {
            inv.setItem(27, createWool(LanguageHelper.getString("core.players.pages.first")));
            inv.setItem(30, createWool(LanguageHelper.getString("core.players.pages.previous")));
            inv.setItem(32, createWool(LanguageHelper.getString("core.players.pages.next")));
            inv.setItem(35, createWool(LanguageHelper.getString("core.players.pages.last")));
        }

        return inv;
    }

    private ItemStack createWool(String text) {
        ItemStack i = new ItemStack(Material.WHITE_WOOL);
        ItemMeta im = i.getItemMeta();
        im.setDisplayName(ChatColor.WHITE + text);
        i.setItemMeta(im);
        return i;
    }
}
