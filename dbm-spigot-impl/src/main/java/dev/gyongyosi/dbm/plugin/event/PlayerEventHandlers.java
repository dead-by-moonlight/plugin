package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.main.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.player.Survivor;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.game.player.SpigotKiller;
import dev.gyongyosi.dbm.plugin.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.sign.Sign;
import dev.gyongyosi.dbm.plugin.sign.SignManager;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public final class PlayerEventHandlers implements Listener {
    private final DbmPlugin plugin;
    private final Set<Material> liquids = new HashSet<>();

    public PlayerEventHandlers(DbmPlugin plugin){
        this.plugin = plugin;
        liquids.add(Material.WATER);
        liquids.add(Material.LAVA);
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent e){
        Optional<SpigotGame> g = plugin.getGame(e.getPlayer().getUniqueId());
        g.ifPresent(game -> game.leaveGame(e.getPlayer()));
        Optional<CreationSession> c = plugin.getCreationSession(e.getPlayer().getUniqueId());
        c.ifPresent(creationSession -> creationSession.leavePlayer(e.getPlayer().getUniqueId()));
        DbmPlayer.removeSavedPerks(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event){
        Player p = event.getPlayer();
        Optional<SpigotGame> optG = plugin.getGame(p.getUniqueId());
        if (optG.isPresent()) {
            if (!event.getMessage().startsWith("/dbm")) {
                event.setCancelled(true);
                p.sendMessage(LanguageHelper.getString("core.players.commandForbidden"));
            }
        }
    }

    @EventHandler
    public void onSignChange(SignChangeEvent event) {
        if ("[dbm join]".equalsIgnoreCase(event.getLine(0))) {
            if (PermissionManager.hasAdminPermissions(event.getPlayer())) {
                SignManager.getInstance(plugin).add(event.getBlock(), event.getLine(1));
                event.getPlayer().sendMessage(LanguageHelper.getString("core.signs.signCreated"));
            }
            else
                event.getPlayer().sendMessage(LanguageHelper.getString("core.commands.permission"));
        }
    }

    @EventHandler
    public void onSignBreak(BlockBreakEvent event){
        if (isSign(event.getBlock())) {
            if (SignManager.getInstance(plugin).isSign(event.getBlock())) {
                Player player = event.getPlayer();
                if (PermissionManager.hasAdminPermissions(player)) {
                    if (SignManager.getInstance(plugin).remove(event.getBlock()))
                        event.getPlayer().sendMessage(LanguageHelper.getString("core.signs.signRemoved"));
                } else {
                    event.getPlayer().sendMessage(LanguageHelper.getString("core.commands.permission"));
                    event.setCancelled(true);
                }
            }
        }
        else {
            if (SignManager.getInstance(plugin).hasSignOnIt(event.getBlock())){
                event.getPlayer().sendMessage(ChatColor.YELLOW + "[Dead by Moonlight]" + ChatColor.WHITE + ": " + LanguageHelper.getString("core.signs.signBlock"));
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e){
        Optional<SpigotGame> optionalGame = plugin.getGame(e.getPlayer().getUniqueId());
        if (optionalGame.isPresent()){
            SpigotGame game = optionalGame.get();
            e.setCancelled(!e.hasBlock() || e.getClickedBlock().getType() != Material.STRIPPED_OAK_WOOD);
            if (!game.getInProgress() && e.getItem() != null && (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)){
                switch (e.getItem().getType()) {
                    case CHEST -> {
                        Optional<Killer> optionalKiller = game.getKiller();
                        if (optionalKiller.isPresent() && optionalKiller.get().getId().equals(e.getPlayer().getUniqueId()))
                            e.getPlayer().openInventory(plugin.makePerkList(true, 0));
                        else
                            e.getPlayer().openInventory(plugin.makePerkList(false, 0));
                    }
                    case TRAPPED_CHEST -> e.getPlayer().openInventory(makeTeamChangeInventory());
                    case RED_WOOL, GREEN_WOOL -> e.getPlayer().openInventory(makeReadyInventory());
                }
            }
            else if (game.getInProgress()){
                DbmPlayer player;
                if (e.getHand() == EquipmentSlot.OFF_HAND)
                    return;
                Optional<SpigotSurvivor> optionalSurvivor = game.getSpigotSurvivors().stream().filter(s -> s.getId().equals(e.getPlayer().getUniqueId())).findFirst();
                boolean isSurvivor = false;
                if (optionalSurvivor.isPresent()){
                    if (!optionalSurvivor.get().canInteract())
                        return;
                    player = optionalSurvivor.get();
                    isSurvivor = true;
                }
                else {
                    Optional<SpigotKiller> optionalKiller = game.getSpigotKiller();
                    if (optionalKiller.isPresent() && optionalKiller.get().getId().equals(e.getPlayer().getUniqueId()))
                        player = optionalKiller.get();
                    else
                        player = null;
                }
                if (player == null)
                    return;
                if (e.hasBlock()) {
                    Block block = e.getClickedBlock();
                    assert block != null;

                    // Pallet throw
                    if (block.getType() == DbmPlugin.PALLET_MATERIAL && isSurvivor) {
                        Survivor s = (Survivor) player;
                        game.addRecoverBlock(block);
                        block.setType(Material.STRIPPED_OAK_WOOD);
                        game.dropPallet(ConvertUtil.toBlockCoordinate(block), s);
                    }

                    Optional<WorldObject> optWo = game.getWorldObject(ConvertUtil.toBlockCoordinate(block));
                    if (optWo.isEmpty())
                        return;

                    WorldObject wo = optWo.get();
                    if (!wo.canInteract(player))
                        return;

                    if (player.getLocation().distance(ConvertUtil.toBlockCoordinate(e.getClickedBlock()).toPosition()) <= Survivor.INTERACT_DISTANCE) {
                        wo.startInteraction(player);
                    } else {
                        player.sendMessage(LanguageHelper.getString("core.players.farAway"));
                    }
                }
            }
        }
        else {
            if (e.hasBlock() && e.getAction() == Action.RIGHT_CLICK_BLOCK && isSign(e.getClickedBlock())){
                if (!PermissionManager.hasPlayerPermissions(e.getPlayer())) {
                    e.getPlayer().sendMessage(LanguageHelper.getString("core.commands.permission"));
                    return;
                }
                Optional<Sign> optSign = SignManager.getInstance(plugin).getSign(e.getClickedBlock());
                if (optSign.isPresent() && PermissionManager.hasPlayerPermissions(e.getPlayer())) {
                    Sign sign = optSign.get();
                    sign.join(e.getPlayer());
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClickEvent(InventoryClickEvent e){
        List<HumanEntity> viewers = new ArrayList<>(e.getViewers());
        for (HumanEntity p : viewers){
            if (p instanceof Player pl){
                Optional<SpigotGame> optionalGame = plugin.getGame(pl.getUniqueId());
                if (optionalGame.isPresent()){
                    SpigotGame g = optionalGame.get();
                    e.setCancelled(true);
                    DbmPlayer player;
                    Optional<Killer> k = g.getKiller();
                    boolean isKiller = k.isPresent() && k.get().getId().equals(pl.getUniqueId());
                    if (isKiller)
                        player = (DbmPlayer) k.get();
                    else
                        player = (DbmPlayer) g.getSurvivors().stream().filter(s -> s.getId().equals(pl.getUniqueId())).findFirst().orElseThrow();
                    if (pl.getOpenInventory().equals(e.getView())){
                        if (!g.getInProgress()) {
                            if (e.getCurrentItem() != null) {
                                if (e.getCurrentItem().getType() == Material.ENCHANTED_BOOK && e.getCurrentItem().getItemMeta() != null) {
                                    try {
                                        Class<?> perkClass = Class.forName(e.getCurrentItem().getItemMeta().getPersistentDataContainer().get(Objects.requireNonNull(NamespacedKey.fromString("classpath")), PersistentDataType.STRING));
                                        player.addPerk(plugin.createPerkWrapper(perkClass, player));
                                    } catch (ClassNotFoundException ex) {
                                        throw new RuntimeException(ex);
                                    }
                                }
                                else if (e.getCurrentItem().getType() == Material.WHITE_WOOL){
                                    int index = LanguageHelper.getString("core.players.perkList").split(" ").length;
                                    int page = Integer.parseInt(e.getView().getTitle().split(" ")[index]);
                                    switch (e.getSlot()) {
                                        case 27 -> pl.openInventory(plugin.makePerkList(isKiller, 0));
                                        case 30 -> pl.openInventory(plugin.makePerkList(isKiller, page - 1));
                                        case 32 -> pl.openInventory(plugin.makePerkList(isKiller, page + 1));
                                        case 35 ->
                                                pl.openInventory(plugin.makePerkList(isKiller, (int) Math.ceil(DeadByMoonlightAPI.getPerks().size() / 27D)));
                                    }
                                }
                                else if (e.getCurrentItem().getType() == Material.ENDER_CHEST)
                                    joinSurvivor(g, pl);
                                else if (e.getCurrentItem().getType() == Material.DIAMOND_SWORD)
                                    joinKiller(g, pl);
                                else if (e.getCurrentItem().getType() == Material.RED_WOOL)
                                    player.setReady(false);
                                else if (e.getCurrentItem().getType() == Material.GREEN_WOOL)
                                    player.setReady(true);
                            }
                        }
                    }
                }
            }
        }
    }

    private Inventory makeReadyInventory() {
        Inventory inventory = Bukkit.createInventory(null, 9, LanguageHelper.getString("core.players.areYouReady"));
        ItemStack itemStack = new ItemStack(Material.RED_WOOL);
        ItemMeta im = itemStack.getItemMeta();
        im.setDisplayName(LanguageHelper.getString("core.players.notReady"));
        itemStack.setItemMeta(im);
        inventory.setItem(0, itemStack);

        ItemStack itemStack2 = new ItemStack(Material.GREEN_WOOL);
        ItemMeta im2 = itemStack2.getItemMeta();
        im2.setDisplayName(LanguageHelper.getString("core.players.ready"));
        itemStack2.setItemMeta(im2);
        inventory.setItem(8,itemStack2);

        return inventory;
    }

    private Inventory makeTeamChangeInventory() {
        Inventory inventory = Bukkit.createInventory(null, 9, LanguageHelper.getString("core.players.chooseTeam"));
        ItemStack itemStack = new ItemStack(Material.ENDER_CHEST);
        ItemMeta im = itemStack.getItemMeta();
        im.setDisplayName(LanguageHelper.getString("core.players.survivor"));
        itemStack.setItemMeta(im);
        inventory.setItem(0, itemStack);

        ItemStack itemStack2 = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta im2 = itemStack2.getItemMeta();
        im2.setDisplayName(LanguageHelper.getString("core.players.killer"));
        itemStack2.setItemMeta(im2);
        inventory.setItem(8,itemStack2);

        return inventory;
    }

    private void joinSurvivor(SpigotGame game, Player p){
        boolean isIn = game.getSurvivors().stream().anyMatch(s -> s.getId().equals(p.getUniqueId()));
        if (isIn)
            p.sendMessage(LanguageHelper.getString("core.players.team.fail.survivor"));
        else {
            boolean isKiller = false;
            if (game.getKiller().isPresent())
                isKiller = game.getKiller().get().getId().equals(p.getUniqueId());
            if (isKiller) {
                game.switchTeam(p);
            }
            p.sendMessage(LanguageHelper.getString("core.players.team.success.survivor"));
        }
    }

    private void joinKiller(SpigotGame game, Player player) {
        if (game.getKiller().isPresent()) {
            if (game.getKiller().get().getId().equals(player.getUniqueId()))
                player.sendMessage(LanguageHelper.getString("core.players.team.fail.killerAlreadyYou"));
            else
                player.sendMessage(LanguageHelper.getString("core.players.team.fail.killerAlreadySelected"));
        }
        else {
            boolean isSurvivor = game.getSurvivors().stream().anyMatch(s -> s.getId().equals(player.getUniqueId()));
            if (isSurvivor) {
                game.switchTeam(player);
                player.sendMessage(LanguageHelper.getString("core.players.team.success.killer"));
            } else throw new IllegalStateException(player.getDisplayName() + " must be a Survivor before trying to switch to Killer.");
        }
    }

    private boolean isSign(Block block) {
        return block.getBlockData() instanceof org.bukkit.block.data.type.Sign || block.getBlockData() instanceof org.bukkit.block.data.type.WallSign;
    }
}
