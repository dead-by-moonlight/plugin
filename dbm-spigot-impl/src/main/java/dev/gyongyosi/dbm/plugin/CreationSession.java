package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;
import dev.gyongyosi.dbm.main.util.VariableHelper;
import dev.gyongyosi.dbm.plugin.game.SpigotCreateArena;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.ArenaFileConfiguration;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PlayerBackup;
import dev.gyongyosi.dbm.plugin.util.SpigotWorldObjectRecord;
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

import java.io.File;
import java.io.IOException;
import java.util.*;

public class CreationSession {
    private static final int EXIT_GATE_MAX_LENGTH = 16;

    public static final Material EXIT_LEVER_MATERIAL = Material.LEVER;
    public static final Material LOBBY_SPAWNPOINT_MATERIAL = Material.IRON_BLOCK;
    public static final Material SURVIVOR_SPAWNPOINT_MATERIAL = Material.GLOWSTONE;
    public static final Material KILLER_SPAWNPOINT_MATERIAL = Material.REDSTONE_BLOCK;
    public static final Material HOOK_MATERIAL = Material.TRIPWIRE_HOOK;
    public static final Material HOOK_BLOCK_MATERIAL = Material.GLASS;
    public static final Material SELECTION_WAND_MATERIAL = Material.BLAZE_ROD;

    private final File file;
    private final DbmPlugin plugin;
    private final Set<UUID> uuids = new HashSet<>();
    private final SpigotCreateArena arena;
    private final List<PlayerBackup> playerBackups = new ArrayList<>();
    private final String arenaName;

    private final Map<UUID, SpigotWorldObjectRecord> selectedWorldObjects = new HashMap<>();

    CreationSession(DbmPlugin plugin, Player player, String arenaName){
        this.plugin = plugin;
        this.arenaName = arenaName;
        this.plugin.removeGame(arenaName);
        File arenaDir = new File(plugin.getDataFolder(), "arenas");
        if (!arenaDir.exists())
            arenaDir.mkdir();
        file = new File(arenaDir + "/" + arenaName + ".yml");
        if (!file.exists()){
            try {
                file.createNewFile();
                player.sendMessage(LanguageHelper.getString("core.creator.arenaCreated"));
            }
            catch(IOException e){
                plugin.getLogger().severe("IOException at creating arena: " + arenaName);
                player.sendMessage(LanguageHelper.getString("core.creator.ioError"));
            }
        }
        else {
            player.sendMessage(LanguageHelper.getString("core.creator.arenaReady"));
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

    public void joinSession(Player player){
        Optional<SpigotGame> g = plugin.getGame(player.getUniqueId());
        if (g.isPresent()) {
            player.sendMessage(LanguageHelper.getString("core.commands.inGame"));
            return;
        }
        Optional<CreationSession> playersSession = plugin.getCreationSession(player.getUniqueId());
        if (playersSession.isPresent()){
            player.sendMessage(LanguageHelper.getString("core.commands.editing"));
            return;
        }
        this.uuids.add(player.getUniqueId());
        PlayerBackup playerBackup = new PlayerBackup(player.getUniqueId());
        playerBackups.add(playerBackup);
        player.getInventory().clear();
        player.getInventory().setContents(makeItems());
        if (arena.getLobbyCoordinate().isPresent() && !player.getLocation().getWorld().getName().equalsIgnoreCase(arena.getWorldName()))
            player.teleport(ConvertUtil.toLocation(arena.getLobbyCoordinate().get()));
        else if (!player.getLocation().getWorld().getName().equalsIgnoreCase(arena.getWorldName())) {
            player.teleport(new Location(Bukkit.getWorld(arena.getWorldName()), 0, 255, 0));
        }
    }

    private ItemStack[] makeItems(){
        List<ItemStack> items = new ArrayList<>();

        items.add(makeItem(SELECTION_WAND_MATERIAL, ChatColor.GOLD, LanguageHelper.getString("core.creator.items.wand")));
        items.add(makeItem(LOBBY_SPAWNPOINT_MATERIAL, ChatColor.GRAY, LanguageHelper.getString("core.creator.items.lobby")));
        items.add(makeItem(SURVIVOR_SPAWNPOINT_MATERIAL, ChatColor.YELLOW, LanguageHelper.getString("core.creator.items.survivor")));
        items.add(makeItem(KILLER_SPAWNPOINT_MATERIAL, ChatColor.RED, LanguageHelper.getString("core.creator.items.killer")));
        items.add(makeItem(HOOK_MATERIAL, ChatColor.DARK_GRAY, LanguageHelper.getString("core.creator.items.hook")));
        items.add(makeItem(EXIT_LEVER_MATERIAL, ChatColor.GREEN, LanguageHelper.getString("core.creator.items.lever")));

        for (WorldObjectConfig w : DeadByMoonlightAPI.getWorldObjectConfigs()) {
            Material m = Material.getMaterial(w.getMaterial());
            if (m == null) {
                plugin.getLogger().severe("Creator Item Material was not found for WorldObject: " + w.getClassPath());
                continue;
            }
            ItemStack itemStack = new ItemStack(m);
            ItemMeta im = Bukkit.getItemFactory().getItemMeta(m);
            im.setDisplayName(ChatColor.WHITE + "" + ChatColor.BOLD + w.getDisplayName());
            im.setLore(List.of(ChatColor.RESET + w.getDescription()));
            itemStack.setItemMeta(im);
            items.add(itemStack);
        }
        return items.toArray(ItemStack[]::new);
    }

    private ItemStack makeItem(Material material, ChatColor color, String name){
        ItemStack itemStack = new ItemStack(material);
        ItemMeta im = itemStack.getItemMeta();
        assert im != null;
        im.setDisplayName(color + name);
        itemStack.setItemMeta(im);
        return itemStack;
    }

    boolean isPlayerEditing(UUID uuid){
        return uuids.contains(uuid);
    }

    public boolean isInTheWorld(Player player){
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

    public void leavePlayer(UUID uuid){
        PlayerBackup playerBackup = null;
        for (PlayerBackup playerBackup1: playerBackups){
            if (playerBackup1.uuid.equals(uuid)){
                playerBackup = playerBackup1;
                break;
            }
        }
        if (playerBackup != null)
            playerBackup.restore();
        uuids.remove(uuid);
        if (uuids.size() == 0){
            finish();
        }
    }

    public void setHook(Location location, Player player) {
        if (arena.addHook(ConvertUtil.toPosition(location)))
            player.sendMessage(LanguageHelper.getString("core.creator.set.hook"));
    }

    public void removeHook(Location location, Player player) {
        if (arena.removeHook(ConvertUtil.toPosition(location)))
            player.sendMessage(LanguageHelper.getString("core.creator.remove.hook"));
    }

    public boolean setWorldObject(Block block, Player player) {
        if (block.getType() == SURVIVOR_SPAWNPOINT_MATERIAL){
            if (arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.SURVIVOR))
                player.sendMessage(LanguageHelper.getString("core.creator.set.survivor"));
        }
        else if (block.getType() == KILLER_SPAWNPOINT_MATERIAL){
            if (arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.KILLER))
                player.sendMessage(LanguageHelper.getString("core.creator.set.killer"));
        }
        else if (block.getType() == LOBBY_SPAWNPOINT_MATERIAL) {

            arena.getLobbyCoordinate().ifPresent(b -> ConvertUtil.toLocation(b).getBlock().setType(Material.AIR));
            if (arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.LOBBY))
                player.sendMessage(LanguageHelper.getString("core.creator.set.lobby"));
        }
        else if (block.getType() == EXIT_LEVER_MATERIAL) {
            if (isLeverLocationValid(block)) {
                if (arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.LEVER))
                    player.sendMessage(LanguageHelper.getString("core.creator.set.lever"));
            } else {
                player.sendMessage(LanguageHelper.getString("core.creator.invalidLever"));
                return false;
            }
        }
        else {
            WorldObjectConfig c = getConfig(block.getType());
            if (c != null) {
                if (arena.addWorldObject(ConvertUtil.toBlockCoordinate(block), c)) {
                    player.sendMessage("§a§l" + c.getDisplayName() + LanguageHelper.getString("core.creator.set.worldObject"));
                }
            }
        }
        return true;
    }

    private boolean isLeverLocationValid(Block block) {
        List<Block> blocks = getBlocksInExitGateFromLever(block).orElse(null);
        if (blocks == null)
            return false;

        return arena.getExitLevers().stream()
                .map(ConvertUtil::toLocation)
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
        Optional<Location[]> optionalBounds = getExitGateBounds(attached, isX);
        if (optionalBounds.isPresent()) {
            Location[] bounds = optionalBounds.get();
            ArrayList<Block> list = getBlocksInBounds(bounds);
            return Optional.of(list);
        }
        return Optional.empty();
    }

    public void removeWorldObject(Block block, Player player){
        if (block.getType() == LOBBY_SPAWNPOINT_MATERIAL || block.getType() == SURVIVOR_SPAWNPOINT_MATERIAL || block.getType() == KILLER_SPAWNPOINT_MATERIAL || block.getType() == EXIT_LEVER_MATERIAL) {
            if (arena.removeSpawnpoint(ConvertUtil.toBlockCoordinate(block))) {
                if (block.getType() == LOBBY_SPAWNPOINT_MATERIAL) {
                    player.sendMessage(LanguageHelper.getString("core.creator.remove.lobby"));
                } else if (block.getType() == SURVIVOR_SPAWNPOINT_MATERIAL) {
                    player.sendMessage(LanguageHelper.getString("core.creator.remove.survivor"));
                } else if (block.getType() == KILLER_SPAWNPOINT_MATERIAL) {
                    player.sendMessage(LanguageHelper.getString("core.creator.remove.killer"));
                } else if (block.getType() == EXIT_LEVER_MATERIAL) {
                    player.sendMessage(LanguageHelper.getString("core.creator.remove.lever"));
                }
            }
        }
        else if (block.getType() == HOOK_BLOCK_MATERIAL) {
            if (arena.removeHook(ConvertUtil.toPosition(block.getLocation())))
                player.sendMessage(LanguageHelper.getString("core.creator.remove.hook"));
        }
        else {
            WorldObjectConfig c = getConfig(block.getType());
            if (c != null) {
                if (arena.removeWorldObject(ConvertUtil.toBlockCoordinate(block), c)) {
                    player.sendMessage("§a§l" + c.getDisplayName() + LanguageHelper.getString("core.creator.remove.worldObject"));
                }
            }
        }
    }

    public void selectWorldObject(Block block, Player player) {
        WorldObjectConfig c = getConfig(block.getType());
        if (c != null) {
            Optional<SpigotWorldObjectRecord> optional = arena.getWorldObjectRecord(ConvertUtil.toBlockCoordinate(block), c);
            if (optional.isPresent()) {
                SpigotWorldObjectRecord record = optional.get();
                if (record.getObjectConfigs() == null) {
                    player.sendMessage(LanguageHelper.getString("core.creator.select.noConfig"));
                } else {
                    selectedWorldObjects.put(player.getUniqueId(), record);
                    player.sendMessage(LanguageHelper.getString("core.creator.select.success"));
                }
            } else {
                player.sendMessage(LanguageHelper.getString("core.creator.select.notObject"));
            }
        } else {
            player.sendMessage(LanguageHelper.getString("core.creator.select.notObject"));
        }
    }

    public List<String> getSelectedKeys(UUID uuid) {
        if (!selectedWorldObjects.containsKey(uuid))
            return new ArrayList<>();
        return new ArrayList<>(selectedWorldObjects.get(uuid).getObjectConfigs().keySet());
    }

    public void setVariable(Player player, String key, String value) {
        if (arena.setGlobalConfig(key, value)) {
            player.sendMessage(LanguageHelper.getString("core.creator.set.variable.global.success"));
        } else {
            player.sendMessage(LanguageHelper.getString("core.creator.set.variable.global.failure"));
        }
    }

    public void setObjectVariable(Player player, String key, String value) {
        if (!selectedWorldObjects.containsKey(player.getUniqueId())) {
            player.sendMessage(LanguageHelper.getString("core.creator.set.variable.object.notSelected"));
            return;
        }
        SpigotWorldObjectRecord selected = selectedWorldObjects.get(player.getUniqueId());
        if (!selected.getObjectConfigs().containsKey(key)) {
            player.sendMessage(LanguageHelper.getString("core.creator.set.variable.object.keyError"));
            return;
        }
        selected.getObjectConfigs().put(key, VariableHelper.convertVariableValue(value));
        player.sendMessage(LanguageHelper.getString("core.creator.set.variable.object.success"));
    }

    private WorldObjectConfig getConfig(Material material) {
        WorldObjectConfig c = null;
        for (WorldObjectConfig config : DeadByMoonlightAPI.getWorldObjectConfigs()) {
            if (Material.getMaterial(config.getMaterial()) == material) {
                c = config;
                break;
            }
        }
        return c;
    }

    HashSet<UUID> getUuids(){
        return new HashSet<>(uuids);
    }

    public String getArenaName(){
        return arenaName;
    }

    public void unselectWorldObject(Player player) {
        if (selectedWorldObjects.remove(player.getUniqueId()) != null) {
            player.sendMessage(LanguageHelper.getString("core.creator.unselect.success"));
        } else {
            player.sendMessage(LanguageHelper.getString("core.creator.unselect.failure"));
        }
    }

    public void setSetting(String path, Object value) {
        arena.setSetting(path, Integer.parseInt(value.toString()));
        // TODO: Send success message to player.
    }

    /**
     * Calculates the bounds of the Exit Gate.
     * @param attached The block the Lever is attached to.
     * @param isX Does the Exit Gate extend on the X axis or not.
     * @return An array with 2 elements: first is the bottom of the side with the lever, second is the top of the other side.
     */
    private Optional<Location[]> getExitGateBounds(Block attached, boolean isX){
        Location[] bounds = new Location[2];
        Material m = attached.getType();
        int i = 0;
        // Bottom block of the exit gate
        while (attached.getLocation().clone().add(0, -i, 0).getBlock().getType() == m && (attached.getLocation().clone().add((isX ? 1 : 0), -i, (isX ? 0 : 1)).getBlock().getType() != m && attached.getLocation().clone().add((isX ? -1 : 0), -i, (isX ? 0 : -1)).getBlock().getType() != m)){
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
        }
        else
            material = leverSideBottom.clone().add((isX ? -1 : 0), 0, (isX ? 0 : -1)).getBlock().getType();
        if (material != m && material != Material.AIR && (otherSideBottom == null || otherSideBottom.getBlock().getType() == Material.AIR || otherSideBottom.getBlock().getType() != m)) {
            for (i = -2; i > -EXIT_GATE_MAX_LENGTH; i--) {
                otherSideBottom = leverSideBottom.clone().add((isX ? i : 0), 0, (isX ? 0 : i));
                if (otherSideBottom.getBlock().getType() == m || otherSideBottom.getBlock().getType() == Material.AIR)
                    break;
            }
            if (i == -EXIT_GATE_MAX_LENGTH)
                return Optional.empty();
        }
        else if (otherSideBottom == null)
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

    private ArrayList<Block> getBlocksInBounds(Location[] bounds){
        ArrayList<Block> list = new ArrayList<>();
        if (bounds != null){
            boolean isX = bounds[0].getBlockZ() == bounds[1].getBlockZ();
            int height = bounds[1].getBlockY() - bounds[0].getBlockY() + 1;
            int length = bounds[0].getBlockX() == bounds[1].getBlockX() ? bounds[1].getBlockZ() - bounds[0].getBlockZ() : bounds[1].getBlockX() - bounds[0].getBlockX();
            for (int i = 0; i < height; i++){
                if (length > 0) {
                    for (int j = 1; j < length; j++) {
                        list.add(bounds[0].clone().add((isX ? j : 0), i, (isX ? 0 : j)).getBlock());
                    }
                }
                else{
                    for (int j = -1; j > length; j--) {
                        list.add(bounds[0].clone().add((isX ? j : 0), i, (isX ? 0 : j)).getBlock());
                    }
                }
            }
        }
        return list;
    }
}
