package dev.gyongyosi.dbm.spigot;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;
import dev.gyongyosi.dbm.main.util.VariableHelper;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.util.SpigotWorldObjectRecord;
import dev.gyongyosi.dbm.spigot.game.SpigotCreateArena;
import dev.gyongyosi.dbm.spigot.arena.ArenaFileConfiguration;
import dev.gyongyosi.dbm.spigot.util.PlayerBackup;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Switch;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class CreationSession {
    public static final Material EXIT_LEVER_MATERIAL = Material.LEVER;
    public static final Material LOBBY_SPAWNPOINT_MATERIAL = Material.IRON_BLOCK;
    public static final Material SURVIVOR_SPAWNPOINT_MATERIAL = Material.GLOWSTONE;
    public static final Material KILLER_SPAWNPOINT_MATERIAL = Material.REDSTONE_BLOCK;
    public static final Material HOOK_MATERIAL = Material.TRIPWIRE_HOOK;
    public static final Material HOOK_BLOCK_MATERIAL = Material.GLASS;
    public static final Material SELECTION_WAND_MATERIAL = Material.BLAZE_ROD;

    private final File file;
    private final dev.gyongyosi.dbm.spigot.DbmPlugin plugin;
    private final Set<UUID> uuids = new HashSet<>();
    private final dev.gyongyosi.dbm.spigot.game.SpigotCreateArena arena;
    private final List<dev.gyongyosi.dbm.spigot.util.PlayerBackup> playerBackups = new ArrayList<>();
    private final String arenaName;

    private final Map<UUID, SpigotWorldObjectRecord> selectedWorldObjects = new HashMap<>();

    CreationSession(DbmPlugin plugin, Player player, String arenaName) {
        this.plugin = plugin;
        this.arenaName = arenaName;
        this.plugin.removeGame(arenaName);
        File arenaDir = new File(plugin.getDataFolder(), "arenas");
        if (!arenaDir.exists())
            arenaDir.mkdir();
        file = new File(arenaDir + "/" + arenaName + ".yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ARENACREATED));
            } catch (IOException e) {
                plugin.getLogger().severe("IOException at creating arena: " + arenaName);
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_IOERROR));
            }
        } else {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ARENAREADY));
        }
        ArenaFileConfiguration fc = ArenaFileConfiguration.loadConfiguration(file);
        if (fc.get("worldname") == null)
            fc.set("worldname", player.getLocation().getWorld().getName());
        if (fc.get("name") == null)
            fc.set("name", arenaName);
        this.arena = new SpigotCreateArena(fc);
        this.arena.spawnEverything();
        joinSession(player);
    }

    public void joinSession(Player player) {
        Optional<SpigotGame> g = plugin.getGame(player.getUniqueId());
        if (g.isPresent()) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_INGAME));
            return;
        }
        Optional<CreationSession> playersSession = plugin.getCreationSession(player.getUniqueId());
        if (playersSession.isPresent()) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_EDITING));
            return;
        }
        this.uuids.add(player.getUniqueId());
        dev.gyongyosi.dbm.spigot.util.PlayerBackup playerBackup = new dev.gyongyosi.dbm.spigot.util.PlayerBackup(player.getUniqueId());
        playerBackups.add(playerBackup);
        player.getInventory().clear();
        player.getInventory().setContents(makeItems());
        for (PotionEffect effect : new ArrayList<>(player.getActivePotionEffects())) {
            player.removePotionEffect(effect.getType());
        }
        if (arena.getLobbyCoordinate().isPresent() && !player.getLocation().getWorld().getName().equalsIgnoreCase(arena.getWorldName()))
            player.teleport(SpigotConverter.getInstance().toLocation(arena.getLobbyCoordinate().get()));
        else if (!player.getLocation().getWorld().getName().equalsIgnoreCase(arena.getWorldName())) {
            player.teleport(new Location(Bukkit.getWorld(arena.getWorldName()), 0, 255, 0));
        }
    }

    private ItemStack[] makeItems() {
        List<ItemStack> items = new ArrayList<>();

        items.add(makeItem(SELECTION_WAND_MATERIAL, ChatColor.GOLD, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ITEMS_WAND)));
        items.add(makeItem(LOBBY_SPAWNPOINT_MATERIAL, ChatColor.GRAY, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ITEMS_LOBBY)));
        items.add(makeItem(SURVIVOR_SPAWNPOINT_MATERIAL, ChatColor.YELLOW, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ITEMS_SURVIVOR)));
        items.add(makeItem(KILLER_SPAWNPOINT_MATERIAL, ChatColor.RED, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ITEMS_KILLER)));
        items.add(makeItem(HOOK_MATERIAL, ChatColor.DARK_GRAY, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ITEMS_HOOK)));
        items.add(makeItem(EXIT_LEVER_MATERIAL, ChatColor.GREEN, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_ITEMS_LEVER)));

        for (var w : DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class)) {
            Material m = Material.getMaterial(w.getMaterial());
            if (m == null) {
                plugin.getLogger().severe("Creator Item Material was not found for WorldObject: " + w.getClassPath());
                continue;
            }
            ItemStack itemStack = new ItemStack(m);
            ItemMeta im = Bukkit.getItemFactory().getItemMeta(m);
            im.setDisplayName(ChatColor.WHITE + String.valueOf(ChatColor.BOLD) + w.getDisplayName());
            im.setLore(List.of(ChatColor.RESET + w.getDescription()));
            itemStack.setItemMeta(im);
            items.add(itemStack);
        }
        return items.toArray(ItemStack[]::new);
    }

    private ItemStack makeItem(Material material, ChatColor color, String name) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta im = itemStack.getItemMeta();
        assert im != null;
        im.setDisplayName(color + name);
        itemStack.setItemMeta(im);
        return itemStack;
    }

    boolean isPlayerEditing(UUID uuid) {
        return uuids.contains(uuid);
    }

    public boolean isInTheWorld(Player player) {
        return player.getLocation().getWorld().getName().equals(arena.getWorldName());
    }

    private void finish() {
        try {
            YamlConfiguration yaml = new YamlConfiguration();
            arena.getSettings().forEach((k, v) -> ArenaFileConfiguration.setYaml(yaml, k, v));
            yaml.save(file);
            arena.removeEverything();
            ArenaLoader.reloadArena(arenaName);
        } catch (IOException e) {
            e.printStackTrace();
        }
        plugin.refreshCreationSessions();
    }

    public void leavePlayer(UUID uuid) {
        dev.gyongyosi.dbm.spigot.util.PlayerBackup playerBackup = null;
        for (PlayerBackup playerBackup1 : playerBackups) {
            if (playerBackup1.uuid.equals(uuid)) {
                playerBackup = playerBackup1;
                break;
            }
        }
        if (playerBackup != null)
            playerBackup.restore();
        uuids.remove(uuid);
        if (uuids.isEmpty()) {
            finish();
        }
    }

    public void setHook(Location location, Player player) {
        if (arena.addHook(SpigotConverter.getInstance().toPosition(location)))
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_HOOK));
    }

    public void removeHook(Location location, Player player) {
        if (arena.removeHook(SpigotConverter.getInstance().toPosition(location)))
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_HOOK));
    }

    public boolean setWorldObject(Block block, Player player) {
        if (block.getType() == SURVIVOR_SPAWNPOINT_MATERIAL) {
            if (arena.addSpawnpoint(SpigotConverter.getInstance().toBlockCoordinate(block), SpawnPointTypeEnum.SURVIVOR))
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_SURVIVOR));
        } else if (block.getType() == KILLER_SPAWNPOINT_MATERIAL) {
            if (arena.addSpawnpoint(SpigotConverter.getInstance().toBlockCoordinate(block), SpawnPointTypeEnum.KILLER))
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_KILLER));
        } else if (block.getType() == LOBBY_SPAWNPOINT_MATERIAL) {

            arena.getLobbyCoordinate().ifPresent(b -> SpigotConverter.getInstance().toLocation(b).getBlock().setType(Material.AIR));
            if (arena.addSpawnpoint(SpigotConverter.getInstance().toBlockCoordinate(block), SpawnPointTypeEnum.LOBBY))
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_LOBBY));
        } else if (block.getType() == EXIT_LEVER_MATERIAL) {
            if (isLeverLocationValid(block)) {
                if (arena.addSpawnpoint(SpigotConverter.getInstance().toBlockCoordinate(block), SpawnPointTypeEnum.LEVER))
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_LEVER));
            } else {
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_INVALIDLEVER));
                return false;
            }
        } else {
            WorldObjectConfig c = getConfig(block.getType());
            if (c != null && arena.addWorldObject(SpigotConverter.getInstance().toBlockCoordinate(block), c)) {
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_WORLDOBJECT, c.getDisplayName()));
            }
        }
        return true;
    }

    private boolean isLeverLocationValid(Block block) {
        List<Block> blocks = getBlocksInExitGateFromLever(block).orElse(null);
        if (blocks == null)
            return false;

        return arena.getExitLevers().stream()
                .map(SpigotConverter.getInstance()::toLocation)
                .map(Location::getBlock)
                .map(this::getBlocksInExitGateFromLever)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .noneMatch(l -> new HashSet<>(l).containsAll(blocks));
    }

    private Optional<List<Block>> getBlocksInExitGateFromLever(Block lever) {
        Switch l = (Switch) lever.getBlockData();
        Block attached = lever.getRelative(l.getFacing().getOppositeFace());
        boolean isX = l.getFacing() == BlockFace.NORTH || l.getFacing() == BlockFace.SOUTH;
        Optional<Location[]> optionalBounds = plugin.getExitGateBounds(attached, isX);
        if (optionalBounds.isPresent()) {
            Location[] bounds = optionalBounds.get();
            ArrayList<Block> list = getBlocksInBounds(bounds);
            return Optional.of(list);
        }
        return Optional.empty();
    }

    public void removeWorldObject(Block block, Player player) {
        if (block.getType() == LOBBY_SPAWNPOINT_MATERIAL || block.getType() == SURVIVOR_SPAWNPOINT_MATERIAL || block.getType() == KILLER_SPAWNPOINT_MATERIAL || block.getType() == EXIT_LEVER_MATERIAL) {
            if (arena.removeSpawnpoint(SpigotConverter.getInstance().toBlockCoordinate(block))) {
                if (block.getType() == LOBBY_SPAWNPOINT_MATERIAL) {
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_LOBBY));
                } else if (block.getType() == SURVIVOR_SPAWNPOINT_MATERIAL) {
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_SURVIVOR));
                } else if (block.getType() == KILLER_SPAWNPOINT_MATERIAL) {
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_KILLER));
                } else if (block.getType() == EXIT_LEVER_MATERIAL) {
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_LEVER));
                }
            }
        } else if (block.getType() == HOOK_BLOCK_MATERIAL) {
            if (arena.removeHook(SpigotConverter.getInstance().toPosition(block.getLocation())))
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_HOOK));
        } else {
            WorldObjectConfig c = getConfig(block.getType());
            if (c != null && arena.removeWorldObject(SpigotConverter.getInstance().toBlockCoordinate(block), c)) {
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_REMOVE_WORLDOBJECT, c.getDisplayName()));
            }
        }
    }

    public void selectWorldObject(Block block, Player player) {
        WorldObjectConfig c = getConfig(block.getType());
        if (c != null) {
            Optional<SpigotWorldObjectRecord> optional = arena.getWorldObjectRecord(SpigotConverter.getInstance().toBlockCoordinate(block), c);
            if (optional.isPresent()) {
                SpigotWorldObjectRecord selectedRecord = optional.get();
                if (selectedRecord.getObjectConfigs() == null) {
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SELECT_NOCONFIG));
                } else {
                    selectedWorldObjects.put(player.getUniqueId(), selectedRecord);
                    player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SELECT_SUCCESS));
                }
            } else {
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SELECT_NOTOBJECT));
            }
        } else {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SELECT_NOTOBJECT));
        }
    }

    public Collection<String> getSelectedKeys(UUID uuid) {
        if (!selectedWorldObjects.containsKey(uuid))
            return new ArrayList<>();

        return arena.getWorldObjectConfig(selectedWorldObjects.get(uuid).getCoordinate()).stream()
                .map(WorldObjectConfig::getDefaultArenaObjectConfig)
                .map(m -> m.orElse(new HashMap<>()))
                .map(Map::keySet)
                .findFirst().orElse(new HashSet<>());
    }

    public void setVariable(Player player, String key, String value) {
        if (arena.setGlobalConfig(key, value)) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_VARIABLE_GLOBAL_SUCCESS));
        } else {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_VARIABLE_GLOBAL_FAILURE));
        }
    }

    public void setObjectVariable(Player player, String key, String value) {
        if (!selectedWorldObjects.containsKey(player.getUniqueId())) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_VARIABLE_OBJECT_NOTSELECTED));
            return;
        }
        SpigotWorldObjectRecord selected = selectedWorldObjects.get(player.getUniqueId());

        var keys = arena.getWorldObjectConfig(selected.getCoordinate()).stream()
                .map(WorldObjectConfig::getDefaultArenaObjectConfig)
                .map(m -> m.orElse(new HashMap<>()))
                .map(Map::keySet)
                .findFirst().orElse(new HashSet<>());

        if (!keys.contains(key)) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_VARIABLE_OBJECT_KEYERROR));
            return;
        }
        selected.getObjectConfigs().put(key, VariableHelper.convertVariableValue(value));
        player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_SET_VARIABLE_OBJECT_SUCCESS));
    }

    private WorldObjectConfig getConfig(Material material) {
        WorldObjectConfig c = null;
        for (var config : DeadByMoonlightApi.getApiInstance().getConfigsOfType(WorldObjectConfig.class)) {
            if (Material.getMaterial(config.getMaterial()) == material) {
                c = config;
                break;
            }
        }
        return c;
    }

    HashSet<UUID> getUuids() {
        return new HashSet<>(uuids);
    }

    public String getArenaName() {
        return arenaName;
    }

    public void unselectWorldObject(Player player) {
        if (selectedWorldObjects.remove(player.getUniqueId()) != null) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_UNSELECT_SUCCESS));
        } else {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_UNSELECT_FAILURE));
        }
    }

    public void setSetting(String path, Object value) {
        arena.setSetting(path, Integer.parseInt(value.toString()));
        // TODO: Send success message to player.
    }

    private ArrayList<Block> getBlocksInBounds(Location[] bounds) {
        ArrayList<Block> list = new ArrayList<>();
        if (bounds != null) {
            boolean isX = bounds[0].getBlockZ() == bounds[1].getBlockZ();
            int height = bounds[1].getBlockY() - bounds[0].getBlockY() + 1;
            int length = bounds[0].getBlockX() == bounds[1].getBlockX() ? bounds[1].getBlockZ() - bounds[0].getBlockZ() : bounds[1].getBlockX() - bounds[0].getBlockX();
            for (int i = 0; i < height; i++) {
                if (length > 0) {
                    for (int j = 1; j < length; j++) {
                        list.add(bounds[0].clone().add((isX ? j : 0), i, (isX ? 0 : j)).getBlock());
                    }
                } else {
                    for (int j = -1; j > length; j--) {
                        list.add(bounds[0].clone().add((isX ? j : 0), i, (isX ? 0 : j)).getBlock());
                    }
                }
            }
        }
        return list;
    }
}
