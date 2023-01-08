package dev.gyongyosi.dbm.plugin;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.util.SpawnPointTypeEnum;
import dev.gyongyosi.dbm.plugin.game.SpigotCreateArena;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.game.SpigotPlayArena;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.ArenaFileConfiguration;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PlayerBackup;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class CreationSession {
    private final File file;
    private final DbmPlugin plugin;
    private final Set<UUID> uuids = new HashSet<>();
    private final SpigotCreateArena arena;
    private final List<PlayerBackup> playerBackups = new ArrayList<>();
    private final String arenaName;

    CreationSession(DbmPlugin plugin, Player player, String arenaName){
        this.plugin = plugin;
        this.arenaName = arenaName;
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
        plugin.saveResource("arena.yml", true);
        File arenaFile = new File(plugin.getDataFolder() + "/arena.yml");
        YamlConfiguration defaults = YamlConfiguration.loadConfiguration(arenaFile);
        plugin.getArena(arenaName).ifPresent(plugin::removeGame);
        fc.set("name", arenaName);
        fc.setDefaults(defaults);
        if (fc.get("worldname") == null)
            fc.set("worldname", player.getLocation().getWorld().getName());
        try {
            fc.save(file);
        }
        catch (IOException e){
            e.printStackTrace();
        }
        this.arena = new SpigotCreateArena(plugin, fc);
        this.arena.spawnEverything();
        joinSession(player);
        arenaFile.delete();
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
        ItemStack gen = makeItem(Material.ENDER_CHEST, ChatColor.AQUA, LanguageHelper.getString("core.creator.items.generator"));
        ItemStack hook = makeItem(Material.TRIPWIRE_HOOK, ChatColor.DARK_GRAY, LanguageHelper.getString("core.creator.items.hook"));
        ItemStack hatch = makeItem(Material.IRON_TRAPDOOR, ChatColor.WHITE, LanguageHelper.getString("core.creator.items.hatch"));
        ItemStack sSpawn = makeItem(Material.GLOWSTONE, ChatColor.YELLOW, LanguageHelper.getString("core.creator.items.survivor"));
        ItemStack kSpawn = makeItem(Material.REDSTONE_BLOCK, ChatColor.RED, LanguageHelper.getString("core.creator.items.killer"));
        ItemStack lSpawn = makeItem(Material.IRON_BLOCK, ChatColor.GRAY, LanguageHelper.getString("core.creator.items.lobby"));
        ItemStack chest = makeItem(Material.CHEST, ChatColor.GOLD, LanguageHelper.getString("core.creator.items.chest"));
        ItemStack totem = makeItem(Material.SKELETON_SKULL, ChatColor.DARK_RED, LanguageHelper.getString("core.creator.items.totem"));
        return new ItemStack[] {gen, hook, hatch, sSpawn, kSpawn, lSpawn, chest, totem};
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
            plugin.addGame(new SpigotPlayArena(plugin, yaml));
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

    public void setWorldObject(Block block, Player player) {
        if (block.getType() == Material.GLOWSTONE){
            arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.SURVIVOR);
            player.sendMessage(LanguageHelper.getString("core.creator.set.survivor"));
        }
        else if (block.getType() == Material.REDSTONE_BLOCK){
            arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.KILLER);
            player.sendMessage(LanguageHelper.getString("core.creator.set.killer"));
        }
        else if (block.getType() == Material.IRON_BLOCK) {
            player.sendMessage(LanguageHelper.getString("core.creator.set.lobby"));
            arena.addSpawnpoint(ConvertUtil.toBlockCoordinate(block), SpawnPointTypeEnum.LOBBY);
        }
        else {
            WorldObjectConfig c = getConfig(block.getType());
            if (c != null) {
                Class<? extends WorldObject> wClass = getClass(c);
                if (c.getMaterial() == null || c.getMaterial().equalsIgnoreCase("air"))
                    arena.addWorldObject(ConvertUtil.toPosition(player.getLocation()), wClass);
                else
                    arena.addWorldObject(ConvertUtil.toBlockCoordinate(block), wClass);

            }
        }
    }

    public void removeWorldObject(Block block, Player player){
        if (block.getType() == Material.GLOWSTONE){
            arena.removeSpawnpoint(ConvertUtil.toBlockCoordinate(block));
            player.sendMessage(LanguageHelper.getString("core.creator.remove.survivor"));
        }
        else if (block.getType() == Material.REDSTONE_BLOCK){
            arena.removeSpawnpoint(ConvertUtil.toBlockCoordinate(block));
            player.sendMessage(LanguageHelper.getString("core.creator.remove.killer"));
        }
        else if (block.getType() == Material.IRON_BLOCK) {
            player.sendMessage(LanguageHelper.getString("core.creator.remove.lobby"));
            arena.removeSpawnpoint(ConvertUtil.toBlockCoordinate(block));
        }
        else {
            WorldObjectConfig c = getConfig(block.getType());
            if (c != null) {
                Class<? extends WorldObject> wClass = getClass(c);
                if (c.getMaterial() == null || c.getMaterial().equalsIgnoreCase("air"))
                    arena.removeWorldObject(ConvertUtil.toPosition(player.getLocation()), wClass);
                else
                    arena.removeWorldObject(ConvertUtil.toBlockCoordinate(block), wClass);

            }
        }
    }

    private WorldObjectConfig getConfig(Material material) {
        WorldObjectConfig c = null;
        List<List<WorldObjectConfig>> worldObjectConfigs = DeadByMoonlightAPI.getWorldObjects().stream()
                .map(Object::getClass)
                .map(DeadByMoonlightAPI::getOwner)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .map(ComponentOwner::getWorldObjectConfigList)
                .toList();
        for (List<WorldObjectConfig> configs : worldObjectConfigs) {
            for (WorldObjectConfig config : configs) {
                if (Material.valueOf(config.getMaterial()) == material) {
                    c = config;
                    break;
                }
            }
            if (c != null)
                break;
        }
        return c;
    }

    private Class<? extends WorldObject> getClass(WorldObjectConfig config) {
        Class<?> clazz = null;
        try {
            clazz = Class.forName(config.getClassPath());
            if (clazz.isAssignableFrom(WorldObject.class)) {
                throw new RuntimeException("Class '" + config.getClassPath() + "' does not extend WorldObject.");
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Class '" + config.getClassPath() + "' not found.", e);
        }

        return (Class<? extends WorldObject>) clazz;
    }

    HashSet<UUID> getUuids(){
        return new HashSet<>(uuids);
    }

    String getArenaName(){
        return arenaName;
    }
}
