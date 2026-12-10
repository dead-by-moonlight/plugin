package dev.gyongyosi.dbm.spigot;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.helper.spigot.SpigotHelper;
import dev.gyongyosi.dbm.helper.spigot.SpigotHelperInstanceImpl;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.AbstractApi;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.command.CommandManager;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import dev.gyongyosi.dbm.spigot.event.CreatorEventHandlers;
import dev.gyongyosi.dbm.spigot.event.KillerEventHandlers;
import dev.gyongyosi.dbm.spigot.event.PlayerEventHandlers;
import dev.gyongyosi.dbm.spigot.event.SurvivorEventHandlers;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import dev.gyongyosi.dbm.spigot.game.aura.AuraFactory;
import dev.gyongyosi.dbm.spigot.integration.BStatsIntegration;
import dev.gyongyosi.dbm.spigot.language.LanguageHelper;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.sign.Sign;
import dev.gyongyosi.dbm.spigot.sign.SignManager;
import dev.gyongyosi.dbm.spigot.util.SpigotBlockCoordinate;
import dev.gyongyosi.dbm.spigot.util.SpigotWorldObjectRecord;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Switch;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.java.JavaPluginLoader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.logging.Level;

import static org.bukkit.block.BlockFace.*;

public class DbmPlugin extends JavaPlugin {

    private final List<SpigotTrial> trialList = new ArrayList<>();
    private final List<CreationSession> creationSessionList = new ArrayList<>();

    private static final String KILLER_AXE_ID = "killer-axe";
    private static final String KILLER_WEAPON_ID = "killer-weapon";
    private static final String SURVIVOR_MELON_ID = "survivor-melon";
    private static final String SPEED_BOOTS_ID = "speed-boots";
    private NamespacedKey axeKey = null;
    private NamespacedKey melonKey = null;
    private NamespacedKey weaponKey = null;
    private NamespacedKey speedBootsKey = null;
    private static final int EXIT_GATE_MAX_LENGTH = 16;
    private boolean error = false;
    private Economy econ = null;

    public DbmPlugin() {
        super();
    }

    protected DbmPlugin(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file) {
        super(loader, description, dataFolder, file);
    }

    private Version getVersionFromManifest() {
        String versionString = null;
        try (InputStream inputStream = DbmPlugin.class.getResourceAsStream("/META-INF/MANIFEST.MF")) {
            if (inputStream != null) {
                Manifest manifest = new Manifest(inputStream);
                Attributes attributes = manifest.getMainAttributes();
                versionString = attributes.getValue("Api-Version");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read manifest", e);
        }

        if (versionString != null && !versionString.isEmpty()) {
            return Version.parse(versionString);
        } else {
            throw new IllegalStateException("Version information not found in manifest");
        }
    }

    private void injectHelper() {
        try {
            var field = SpigotHelper.class.getDeclaredField("instance");
            field.setAccessible(true);
            field.set(null, new SpigotHelperInstanceImpl());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onLoad() {
        getLogger().info("Injecting Helper");
        injectHelper();
        getLogger().info("Loading settings");
        SettingsLoader.loadSettings(this);
        getLogger().info("Injecting API");
        try {
            var f = ApiHolder.class.getDeclaredField("deadByMoonlightApi");
            f.setAccessible(true);
            f.set(null, SettingsLoader.getApi(getVersionFromManifest()));
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to inject API.", e);
            error = true;
            return;
        }
        getLogger().info("Initializing languages");
        langInit();
        getLogger().info("Registering Components");
        Extension extension = SpigotHelper.getInstance().getExtension(this);
        try {
            ApiHolder.getApi().registerExtension(extension);
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to register Components.", e);
            error = true;
        }
        getLogger().info("Initializing Auras");
        auraInit();
        getLogger().info("Registering classes for serialization");
        ConfigurationSerialization.registerClass(SpigotBlockCoordinate.class);
        ConfigurationSerialization.registerClass(SpigotWorldObjectRecord.class);
        ConfigurationSerialization.registerClass(Sign.class);
    }

    @Override
    public void onEnable() {
        if (error) {
            getLogger().severe("An error occurred while loading the plugin.");
            getLogger().severe("Dead by Moonlight will be disabled.");
            this.setEnabled(false);
            return;
        }
        if (!Bukkit.getPluginManager().isPluginEnabled("ProtocolLib")) {
            getLogger().severe("ProtocolLib is not installed or not enabled.");
            getLogger().severe("Dead by Moonlight will be disabled.");
            this.setEnabled(false);
            return;
        }
        var economy = setupEconomy();
        if (economy && !SettingsLoader.isVaultIntegration()) {
            getLogger().warning("Vault is enabled, but integration is turned off.");
        } else if (!economy && SettingsLoader.isVaultIntegration()) {
            getLogger().severe("Vault is not enabled, but integration is turned on, disabling integration.");
            SettingsLoader.disableVaultIntegration();
        }
        getLogger().info("Registering Spigot event handlers");
        getServer().getPluginManager().registerEvents(new PlayerEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new SurvivorEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new KillerEventHandlers(this), this);
        getServer().getPluginManager().registerEvents(new CreatorEventHandlers(this), this);
        YamlConfiguration config = Bukkit.getServer().spigot().getConfig();
        if (config.getInt("world-settings.default.entity-tracking-range.players") < 128) {
            getLogger().warning("Please increase Default player tracking distance to 128 or above in your spigot.yml " +
                    "file in order to see Auras normally. To measure the amount you need for this setting, go to your " +
                    "largest Arena, and measure the greatest difference between any 2 points in that Arena. " +
                    "(Example: entity-tracking-range.players = 128)");
        }
        CommandManager manager = new CommandManager(this);
        getCommand("dbm").setExecutor(manager);
        getCommand("dbm").setTabCompleter(manager);
        getLogger().info("Initializing signs");
        SignManager.getInstance(this);
        getLogger().info("Initializing DbM event listeners");
        ((AbstractApi) ApiHolder.getApi()).setFinalized();
        getLogger().info("Initialization was completed successfully, the API is now finalized");
        getLogger().info("Initializing Arenas");
        dev.gyongyosi.dbm.spigot.ArenaLoader.initialize(this);
        getLogger().info("Creating Trials");
        dev.gyongyosi.dbm.spigot.ArenaLoader.getArenaNames().forEach(this::addGame);
        getLogger().log(Level.INFO, "API Version: {0}", ApiHolder.getApi().getApiVersion());
        getLogger().log(Level.INFO, "Plugin Version: {0}", getDescription().getVersion());
        BStatsIntegration.initBStats(this);
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return true;
    }

    @Override
    public void onDisable() {
        try {
            var trials = List.copyOf(trialList);
            trialList.clear();
            trials.forEach(this::disposeTrial);
            creationSessionList.forEach(this::removeCreationSession);
        } finally {
            if (ApiHolder.getApi() instanceof AbstractApi api) {
                try {
                    api.getPerkCache().close();
                } catch (RuntimeException e) {
                    getLogger().log(Level.SEVERE, "Could not save the perk cache during shutdown.", e);
                }
            }
        }
    }

    private void auraInit() {
        AuraFactory.setInstance(Bukkit.getBukkitVersion().substring(0, Bukkit.getBukkitVersion().indexOf("-")));
        AuraFactory.getInstance().createPacketListener(this);
    }

    private void langInit() {
        LanguageHelper.createAndLoadConfig(this);
        LanguageHelper.updateTextsYaml(this);
        LanguageHelper.importMissingTextsToOtherLanguages(this, YamlConfiguration.loadConfiguration(new File(getDataFolder() + "/language/en.yml")));
    }

    private void addGame(String arenaName) {
        SpigotTrial g = new SpigotTrial(this, ArenaLoader.getArenaConfiguration(arenaName));
        trialList.add(g);
    }

    private void disposeTrial(SpigotTrial trial) {
        try {
            trial.dispose();
        } catch (RuntimeException e) {
            getLogger().log(Level.WARNING, "Could not dispose trial " + trial.getArenaName(), e);
        }
    }

    public void removeGame(String arenaName) {
        var removed = trialList.stream().filter(trial -> trial.getArenaName().equals(arenaName)).toList();
        trialList.removeAll(removed);
        removed.forEach(this::disposeTrial);
    }

    private void removeCreationSession(CreationSession c) {
        c.getUuids().forEach(c::leavePlayer);
    }

    public Optional<SpigotTrial> getGame(String arenaName) {
        for (SpigotTrial g : trialList) {
            if (g.getArenaName().equals(arenaName))
                return Optional.of(g);
        }
        return Optional.empty();
    }

    public Optional<SpigotTrial> getGame(UUID uuid) {
        var p = Cache.getPlayer(uuid);
        return p.map(dbmPlayer -> (SpigotTrial) dbmPlayer.getTrial());
    }

    public List<SpigotTrial> getTrialList() {
        return new ArrayList<>(trialList);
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
        List<CreationSession> emptySessions = creationSessionList.stream().filter(x -> x.getUuids().isEmpty()).toList();
        emptySessions.stream()
                .map(CreationSession::getArenaName)
                .filter(dev.gyongyosi.dbm.spigot.ArenaLoader::isArenaLoaded)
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

    public Inventory makePerkList(boolean killer, int page) {
        List<PerkImpl<PerkCore>> perkList = ApiHolder.getApi().getComponentsOfType(PerkCore.class).stream()
                .map(c -> ReflectionHelper.createPerk(c, null))
                .filter(p -> (killer && p.getConfig().getPlayerTypes().contains(DbmPlayerTypeEnum.KILLER)) || (!killer && p.getConfig().getPlayerTypes().contains(DbmPlayerTypeEnum.SURVIVOR)))
                .sorted()
                .toList();

        Inventory inv = Bukkit.createInventory(null, (perkList.size() > 27 ? 36 : 27), LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PERKLIST) + (perkList.size() > 27 ? (" " + (page + 1)) : ""));
        int currentSlot = 0;
        for (int i = 27 * page; i < perkList.size() && currentSlot < 27; i++) {
            inv.setItem(currentSlot++, SpigotConverter.getInstance().getPerkItem(perkList.get(i)));
        }
        if (perkList.size() > 27) {
            inv.setItem(27, createWool(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PAGES_FIRST)));
            inv.setItem(30, createWool(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PAGES_PREVIOUS)));
            inv.setItem(32, createWool(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PAGES_NEXT)));
            inv.setItem(35, createWool(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PAGES_LAST)));
        }

        return inv;
    }

    public Block getBlockInFront(Player p, boolean canFastVault) {
        Location l = p.getLocation();
        org.bukkit.World w = l.getWorld();
        BlockFace bf = p.getFacing();
        Block vaultB = null;
        assert w != null;
        if (bf == NORTH || bf == NORTH_NORTH_EAST || bf == NORTH_NORTH_WEST) {
            vaultB = w.getBlockAt(l.getBlockX(), l.getBlockY(), l.getBlockZ() - 1);
        } else if (bf == SOUTH || bf == SOUTH_SOUTH_EAST || bf == SOUTH_SOUTH_WEST) {
            vaultB = w.getBlockAt(l.getBlockX(), l.getBlockY(), l.getBlockZ() + 1);
        } else if (bf == EAST || bf == EAST_NORTH_EAST || bf == EAST_SOUTH_EAST) {
            vaultB = w.getBlockAt(l.getBlockX() + 1, l.getBlockY(), l.getBlockZ());
        } else if (bf == WEST || bf == WEST_NORTH_WEST || bf == WEST_SOUTH_WEST) {
            vaultB = w.getBlockAt(l.getBlockX() - 1, l.getBlockY(), l.getBlockZ());
        }

        if (canFastVault && p.isSprinting() && !vaultB.getType().isSolid()) {
            if (bf == NORTH || bf == NORTH_NORTH_EAST || bf == NORTH_NORTH_WEST) {
                vaultB = w.getBlockAt(l.getBlockX(), l.getBlockY(), l.getBlockZ() - 2);
            } else if (bf == SOUTH || bf == SOUTH_SOUTH_EAST || bf == SOUTH_SOUTH_WEST) {
                vaultB = w.getBlockAt(l.getBlockX(), l.getBlockY(), l.getBlockZ() + 2);
            } else if (bf == EAST || bf == EAST_NORTH_EAST || bf == EAST_SOUTH_EAST) {
                vaultB = w.getBlockAt(l.getBlockX() + 2, l.getBlockY(), l.getBlockZ());
            } else if (bf == WEST || bf == WEST_NORTH_WEST || bf == WEST_SOUTH_WEST) {
                vaultB = w.getBlockAt(l.getBlockX() - 2, l.getBlockY(), l.getBlockZ());
            }
        }
        return vaultB;
    }

    public boolean isVault(Block vaultB) {
        if (!vaultB.getType().isOccluding())
            return false;
        if (CoreGameRule.getPalletMaterials().containsValue(vaultB.getType()))
            return true;
        Location bL = vaultB.getLocation();
        org.bukkit.World w = bL.getWorld();
        if (vaultB.getType().isSolid() && (w.getBlockAt(bL.getBlockX(), bL.getBlockY() + 1, bL.getBlockZ()).getType() == Material.AIR || w.getBlockAt(bL.getBlockX(), bL.getBlockY() + 1, bL.getBlockZ()).getType() == Material.REDSTONE_WIRE) && w.getBlockAt(bL.getBlockX(), bL.getBlockY() + 2, bL.getBlockZ()).getType() == Material.AIR) {
            if (w.getBlockAt(bL.getBlockX() + 1, bL.getBlockY() + 1, bL.getBlockZ()).getType().isSolid()) {
                return w.getBlockAt(bL.getBlockX() - 1, bL.getBlockY() + 1, bL.getBlockZ()).getType().isSolid();
            } else if (w.getBlockAt(bL.getBlockX(), bL.getBlockY() + 1, bL.getBlockZ() + 1).getType().isSolid()) {
                return w.getBlockAt(bL.getBlockX(), bL.getBlockY() + 1, bL.getBlockZ() - 1).getType().isSolid();
            }
        }
        return false;
    }

    private ItemStack createWool(String text) {
        ItemStack i = new ItemStack(Material.WHITE_WOOL);
        ItemMeta im = i.getItemMeta();
        im.setDisplayName(ChatColor.WHITE + text);
        i.setItemMeta(im);
        return i;
    }

    public NamespacedKey getAxeKey() {
        if (axeKey == null) {
            axeKey = new NamespacedKey(this, KILLER_AXE_ID);
        }
        return axeKey;
    }

    public NamespacedKey getMelonKey() {
        if (melonKey == null) {
            melonKey = new NamespacedKey(this, SURVIVOR_MELON_ID);
        }
        return melonKey;
    }

    public NamespacedKey getWeaponKey() {
        if (weaponKey == null) {
            weaponKey = new NamespacedKey(this, KILLER_WEAPON_ID);
        }
        return weaponKey;
    }

    public NamespacedKey getSpeedBootsKey() {
        if (speedBootsKey == null) {
            speedBootsKey = new NamespacedKey(this, SPEED_BOOTS_ID);
        }
        return speedBootsKey;
    }

    public Economy getEconomy() {
        return econ;
    }

    public boolean isInRow(Position position, BlockCoordinate b1, BlockCoordinate b2) {
        int x1 = b1.getX().intValue();
        int z1 = b1.getZ().intValue();
        int x2 = b2.getX().intValue();
        int z2 = b2.getZ().intValue();
        if (x1 == x2 && z1 > z2) {
            int temp = z1;
            z1 = z2;
            z2 = temp;
        } else if (z1 == z2 && x1 > x2) {
            int temp = x1;
            x1 = x2;
            x2 = temp;
        }
        return ((x1 == x2 && position.getX().intValue() == x1 && z1 < position.getZ().doubleValue() && z2 > position.getZ().doubleValue()) || (z1 == z2 && position.getZ().intValue() == z1 && x1 < position.getX().doubleValue() && x2 > position.getX().doubleValue()));
    }

    public Optional<Location[]> getBlocksInExitGateFromLever(Block lever) {
        Switch l = (Switch) lever.getBlockData();
        Block attached = lever.getRelative(l.getFacing().getOppositeFace());
        boolean isX = l.getFacing() == BlockFace.NORTH || l.getFacing() == BlockFace.SOUTH;
        return getExitGateBounds(attached, isX);
    }

    /**
     * Calculates the bounds of the Exit Gate.
     *
     * @param attached The block the Lever is attached to.
     * @param isX      Does the Exit Gate extend on the X axis or not.
     * @return An array with 2 elements: first is the bottom of the side with the lever, second is the top of the other side.
     */
    public Optional<Location[]> getExitGateBounds(Block attached, boolean isX) {
        Location[] bounds = new Location[2];
        Material m = attached.getType();
        int i = 0;
        // Bottom block of the exit gate
        while (attached.getLocation().clone().add(0, -i, 0).getBlock().getType() == m && (attached.getLocation().clone().add((isX ? 1 : 0), -i, (isX ? 0 : 1)).getBlock().getType() != m && attached.getLocation().clone().add((isX ? -1 : 0), -i, (isX ? 0 : -1)).getBlock().getType() != m)) {
            i++;
        }
        Location leverSideBottom = attached.getLocation().clone().add(0, -i + 1, 0);
        // Other side of the exit gate
        Location otherSideBottom = null;
        Material material = leverSideBottom.clone().add((isX ? 1 : 0), 0, (isX ? 0 : 1)).getBlock().getType();
        if (material != m && material != Material.AIR) {
            for (i = 2; i < EXIT_GATE_MAX_LENGTH; i++) {
                otherSideBottom = leverSideBottom.clone().add((isX ? i : 0), 0, (isX ? 0 : i));
                if (otherSideBottom.getBlock().getType() == m || otherSideBottom.getBlock().getType() == Material.AIR)
                    break;
            }
        } else
            material = leverSideBottom.clone().add((isX ? -1 : 0), 0, (isX ? 0 : -1)).getBlock().getType();
        if (material != m && material != Material.AIR && (otherSideBottom == null || otherSideBottom.getBlock().getType() == Material.AIR || otherSideBottom.getBlock().getType() != m)) {
            for (i = -2; i > -EXIT_GATE_MAX_LENGTH; i--) {
                otherSideBottom = leverSideBottom.clone().add((isX ? i : 0), 0, (isX ? 0 : i));
                if (otherSideBottom.getBlock().getType() == m || otherSideBottom.getBlock().getType() == Material.AIR)
                    break;
            }
            if (i == -EXIT_GATE_MAX_LENGTH)
                return Optional.empty();
        } else if (otherSideBottom == null)
            return Optional.empty();
        // Top of the exit gate
        i = 0;
        while (leverSideBottom.clone().add(0, i, 0).getBlock().getType() == m) {
            i++;
        }
        int height = i;
        i = 1;
        while (otherSideBottom.clone().add(0, i, 0).getBlock().getType() == m) {
            i++;
        }
        if (i < height)
            height = i;
        if (height < 2)
            return Optional.empty();
        Location otherSideTop = otherSideBottom.add(0, height - 1, 0);
        bounds[0] = leverSideBottom;
        bounds[1] = otherSideTop;
        return Optional.of(bounds);
    }
}
