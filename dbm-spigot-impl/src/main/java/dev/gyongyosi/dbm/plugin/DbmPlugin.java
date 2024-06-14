package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkItemImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.plugin.command.CommandManager;
import dev.gyongyosi.dbm.plugin.event.CreatorEventHandlers;
import dev.gyongyosi.dbm.plugin.event.KillerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.PlayerEventHandlers;
import dev.gyongyosi.dbm.plugin.event.SurvivorEventHandlers;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.game.aura.AuraFactory;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.sign.Sign;
import dev.gyongyosi.dbm.plugin.sign.SignManager;
import dev.gyongyosi.dbm.plugin.util.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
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
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.java.JavaPluginLoader;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.bukkit.block.BlockFace.*;

public class DbmPlugin extends JavaPlugin {

    private final List<SpigotGame> gameList = new ArrayList<>();
    private final List<CreationSession> creationSessionList = new ArrayList<>();

    public static final Material PALLET_MATERIAL = Material.OAK_FENCE_GATE;
    public static final Material DROPPED_PALLET_MATERIAL = Material.STRIPPED_OAK_WOOD;
    private static final int EXIT_GATE_MAX_LENGTH = 16;

    public DbmPlugin() {
        super();
    }

    protected DbmPlugin(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file) {
        super(loader, description, dataFolder, file);
    }

    @Override
    public void onLoad() {
        ConfigurationSerialization.registerClass(SpigotBlockCoordinate.class);
        ConfigurationSerialization.registerClass(SpigotWorldObjectRecord.class);
        ConfigurationSerialization.registerClass(Sign.class);
        getLogger().info("Registered classes for serialization.");
        auraInit();
        getLogger().info("Initialized auras.");
        langInit();
        getLogger().info("Initialized languages.");
        ComponentOwner o = DbmPluginHelper.getComponentOwner(this);
        DeadByMoonlightAPI.registerComponentOwner(o);
        getLogger().info("Registered core components.");
    }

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
        if (config.getInt("world-settings.default.entity-tracking-range.players") < 128) {
            getLogger().warning("Please increase Default player tracking distance to 128 or above in your spigot.yml " +
                    "file in order to see Auras normally. To measure the amount you need for this setting, go to your " +
                    "largest Arena, and measure the greatest difference between any 2 points in that Arena. " +
                    "(Example: entity-tracking-range.players = 128)");
        }
        CommandManager manager = new CommandManager(this);
        getCommand("dbm").setExecutor(manager);
        getCommand("dbm").setTabCompleter(manager);
        ArenaLoader.initialize(this);
        ArenaLoader.getArenaNames().forEach(this::addGame);
        SignManager.getInstance(this);
    }

    @Override
    public void onDisable() {
        gameList.forEach(g -> g.tryEnd(true));
    }

    private void auraInit() {
        AuraFactory.setInstance(Bukkit.getBukkitVersion().substring(0, Bukkit.getBukkitVersion().indexOf("-")));
        AuraFactory.getInstance().createPacketListener(this);
    }

    private void langInit() {
        LanguageHelper.createAndLoadConfig(this);
        LanguageHelper.updateTextsYaml(this, "english.yml");
    }

    private void addGame(String arenaName) {
        SpigotGame g = new SpigotGame(this, ArenaLoader.getArenaConfiguration(arenaName));
        gameList.add(g);
    }

    public void reload() {
        // TODO
        SignManager.reset();
    }

    public void removeGame(String arenaName) {
        gameList.stream().filter(g -> g.getArenaName().equals(arenaName)).forEach(g -> g.tryEnd(true));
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
        var p = Cache.getPlayer(uuid);
        return p.map(dbmPlayer -> (SpigotGame) dbmPlayer.getGame());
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
        List<CreationSession> emptySessions = creationSessionList.stream().filter(x -> x.getUuids().isEmpty()).toList();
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

    public PerkImpl createPerk(Class<?> perkClass) {
        var perk = new PerkImpl(DeadByMoonlightAPI.getOwner(perkClass).orElseThrow(), (PerkCore) DeadByMoonlightAPI.instantiateObject(perkClass));
        perk.setPerkItem(new PerkItemImpl(perk.getDisplayName()));
        return perk;
    }

    public Inventory makePerkList(boolean killer, int page) {
        List<Pair<ComponentOwner, PerkImpl>> perkList = DeadByMoonlightAPI.getPerks().stream()
                .map(c -> new Pair<>(DeadByMoonlightAPI.getOwner(c).orElseThrow(), createPerk(c)))
                .filter(p -> (killer && p.second().getConfig().getPlayerTypes().contains(DbmPlayerTypeEnum.KILLER)) || (!killer && p.second().getConfig().getPlayerTypes().contains(DbmPlayerTypeEnum.SURVIVOR)))
                .toList();

        Inventory inv = Bukkit.createInventory(null, (perkList.size() >= 27 ? 36 : 27), LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_PERKLIST) + (perkList.size() >= 27 ? (" " + (page + 1)) : ""));
        int currentSlot = 0;
        for (int i = 27 * page; i < perkList.size() && currentSlot < 27; i++) {
            Pair<ComponentOwner, PerkImpl> p = perkList.get(i);
            PerkImpl perkImpl = new PerkImpl(p.first(), p.second().getCore());
            perkImpl.setPerkItem(new PerkItemImpl(perkImpl.getDisplayName()));
            inv.setItem(currentSlot++, ConvertUtil.getPerkItem(perkImpl));
        }
        if (perkList.size() >= 27) {
            inv.setItem(27, createWool(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_PAGES_FIRST)));
            inv.setItem(30, createWool(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_PAGES_PREVIOUS)));
            inv.setItem(32, createWool(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_PAGES_NEXT)));
            inv.setItem(35, createWool(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_PAGES_LAST)));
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

        if (canFastVault && p.isSprinting()) {
            if (!vaultB.getType().isSolid()) {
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
        }
        return vaultB;
    }

    public boolean isVault(Block vaultB) {
        if (!vaultB.getType().isOccluding())
            return false;
        if (vaultB.getType() == DROPPED_PALLET_MATERIAL)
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
