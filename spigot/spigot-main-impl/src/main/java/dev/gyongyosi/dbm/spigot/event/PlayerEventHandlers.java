package dev.gyongyosi.dbm.spigot.event;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.game.menu.ClickType;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.worldobject.Interactable;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.event.player.both.PlayerMoveEventImpl;
import dev.gyongyosi.dbm.main.event.player.both.VaultEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.KillerBrokePalletEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.ItemInteractionEventImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuClickArgsImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.CoreGameRule;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import dev.gyongyosi.dbm.spigot.game.player.SpigotKiller;
import dev.gyongyosi.dbm.spigot.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.spigot.game.player.menu.SpigotMenuManager;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.sign.Sign;
import dev.gyongyosi.dbm.spigot.sign.SignManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.function.Predicate;

public final class PlayerEventHandlers implements Listener {
    private final DbmPlugin plugin;

    public PlayerEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onMove(PlayerMoveEvent e) {
        var pl = Cache.getPlayer(e.getPlayer().getUniqueId());
        if (pl.isEmpty())
            return;
        var player = pl.get();
        var game = ((SpigotTrial) player.getTrial());
        if (!game.getInProgress())
            return;

        if (player instanceof Survivor s && !s.getHealth().getState().isInGame())
            return;

        boolean moved = e.getTo() != null && e.getFrom().distance(e.getTo()) > 0;
        if (moved)
            game.updateObjectAuras(player);

        Location location = moved ? e.getTo() : e.getFrom();
        var liquids = CoreGameRule.getLiquids();
        if (liquids.contains(location.getBlock().getType()) || liquids.contains(location.clone().add(0, -1, 0).getBlock().getType())) {
            return;
        }

        Optional<SpigotSurvivor> optSurvivor = player instanceof SpigotSurvivor s ? Optional.of(s) : Optional.empty();
        Optional<SpigotKiller> optKiller = player instanceof SpigotKiller k ? Optional.of(k) : Optional.empty();

        if (optSurvivor.isPresent() && !optSurvivor.get().getHealth().getState().isInGame())
            return;

        Player p = e.getPlayer();
        // Vault
        Toggleable sJump = player.getJumpTimer();
        Block vaultB;
        vaultB = plugin.getBlockInFront(p, optSurvivor.isPresent());
        BlockCoordinate vaultCoordinate = SpigotConverter.getInstance().toBlockCoordinate(vaultB);
        boolean isVault = plugin.isVault(vaultB) && p.getLocation().getY() - p.getLocation().getBlockY() == 0 &&
                (
                        (optKiller.isPresent() && !CoreGameRule.getPalletMaterials().containsValue(vaultB.getType()) && optKiller.get().getCarrying().isEmpty() && !optKiller.get().isLunging() && !optKiller.get().isAttackCooldown())
                                ||
                                (optSurvivor.isPresent() && optSurvivor.get().canInteract() && !game.isVaultBlocked(vaultCoordinate))
                );
        Location vaultBMiddle = vaultB.getLocation().clone().add(0.5, 0, 0.5);
        isVault = isVault && (optSurvivor.isPresent() || e.getPlayer().getLocation().distance(vaultBMiddle) < 1); // Killer can jump through fast otherwise
        if (isVault) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, Integer.MAX_VALUE, 0));
            if (e.getFrom().getY() < Objects.requireNonNull(e.getTo()).getY() && !sJump.isOn()) {
                sJump.on();
                Optional<Killer> killer = game.getKiller();
                if (p.isSprinting() && killer.isPresent()) {
                    killer.get().alert(new AlertReasonBuilder().setFastVault().setDbmPlayer(player).build(), SpigotConverter.getInstance().toPosition(p.getLocation()));
                }
                player.getTrial().runEvent(new VaultEventImpl(player, p.isSprinting(), vaultCoordinate));
                if (player instanceof SurvivorImpl s) {
                    s.vaultBlock(vaultCoordinate, !CoreGameRule.getPalletMaterials().containsValue(vaultB.getType()));
                    if (game.getKiller().isPresent() && game.getKiller().get().isInTerrorRadius(SpigotConverter.getInstance().toPosition(p.getLocation())) && p.isSprinting())
                        s.addPoints(PointCategoryEnum.BOLDNESS, 100, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_VAULT), true);
                }
            }
        } else {
            p.removePotionEffect(PotionEffectType.DOLPHINS_GRACE);
            if (e.getFrom().getY() < Objects.requireNonNull(e.getTo()).getY() && e.getFrom().getBlock().getType() != Material.LADDER && !p.isOnGround() && !sJump.isOn()) {
                if (!p.teleport(e.getFrom())) {
                    e.setCancelled(true);
                }
            }
        }

        player.getTrial().runEvent(new PlayerMoveEventImpl(player, SpigotConverter.getInstance().toPosition(e.getFrom()), SpigotConverter.getInstance().toPosition(e.getTo())));
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onDisconnect(PlayerQuitEvent e) {
        Optional<SpigotTrial> g = plugin.getGame(e.getPlayer().getUniqueId());
        g.ifPresent(game -> game.leaveGame(e.getPlayer()));
        Optional<CreationSession> c = plugin.getCreationSession(e.getPlayer().getUniqueId());
        c.ifPresent(creationSession -> creationSession.leavePlayer(e.getPlayer().getUniqueId()));
        DbmPlayerImpl.removeSavedPerks(e.getPlayer().getUniqueId());
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player p = event.getPlayer();
        Optional<SpigotTrial> optG = plugin.getGame(p.getUniqueId());
        if (optG.isPresent()) {
            if (!event.getMessage().startsWith("/dbm")) {
                event.setCancelled(true);
                p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_FORBIDDEN));
            }
        }
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onSignChange(SignChangeEvent event) {
        if ("[dbm join]".equalsIgnoreCase(event.getLine(0))) {
            if (PermissionManager.hasAdminPermissions(event.getPlayer())) {
                dev.gyongyosi.dbm.spigot.sign.SignManager.getInstance(plugin).add(event.getBlock(), event.getLine(1));
                event.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_SIGNCREATED));
            } else
                event.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
        }
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onBreak(BlockBreakEvent event) {
        if (isSign(event.getBlock())) {
            if (dev.gyongyosi.dbm.spigot.sign.SignManager.getInstance(plugin).isSign(event.getBlock())) {
                Player player = event.getPlayer();
                if (PermissionManager.hasAdminPermissions(player)) {
                    if (dev.gyongyosi.dbm.spigot.sign.SignManager.getInstance(plugin).remove(event.getBlock()))
                        event.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_SIGNREMOVED));
                } else {
                    event.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
                    event.setCancelled(true);
                }
            }
        } else {
            if (dev.gyongyosi.dbm.spigot.sign.SignManager.getInstance(plugin).hasSignOnIt(event.getBlock())) {
                event.getPlayer().sendMessage(ChatColor.YELLOW + "[Dead by Moonlight]" + ChatColor.WHITE + ": " + LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_SIGNBLOCK));
                event.setCancelled(true);
            } else {
                var optP = Cache.getPlayer(event.getPlayer().getUniqueId());
                if (optP.isEmpty())
                    return;
                var player = optP.get();
                if (player instanceof Survivor || !player.getTrial().getInProgress() && !CoreGameRule.getPalletMaterials().containsValue(event.getBlock().getType())) {
                    event.setCancelled(true);
                } else if (player instanceof Killer k) {
                    var itemStack = event.getPlayer().getInventory().getItemInMainHand();
                    if (itemStack.getItemMeta() == null || !itemStack.getItemMeta().getPersistentDataContainer().has(plugin.getAxeKey())) {
                        event.setCancelled(true);
                        return;
                    }
                    k.addPoints(PointCategoryEnum.BRUTALITY, 100, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_DESTRUCTION), true);
                    event.setDropItems(false);
                    var pallets = new HashSet<Block>();
                    getPallets(event.getBlock(), pallets, true);
                    pallets.forEach(b -> b.setType(Material.AIR));
                    var pList = pallets.stream()
                            .map(SpigotConverter.getInstance()::toBlockCoordinate)
                            .map(b -> (BlockCoordinate)b)
                            .toList();
                    KillerBrokePalletEventImpl e = new KillerBrokePalletEventImpl(k, pList);
                    k.getTrial().runEvent(e);
                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Optional<SpigotTrial> optionalGame = plugin.getGame(e.getPlayer().getUniqueId());
        if (optionalGame.isPresent()) {
            SpigotTrial trial = optionalGame.get();
            e.setCancelled((!e.hasBlock() || !CoreGameRule.getPalletMaterials().containsValue(e.getClickedBlock().getType())) && (trial.getInProgress() || (e.getItem() != null && e.getItem().getType() != Material.WRITTEN_BOOK)));
            if (!trial.getInProgress() && e.getItem() != null && (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)) {
                switch (e.getItem().getType()) {
                    case CHEST -> {
                        Optional<Killer> optionalKiller = trial.getKiller();
                        if (optionalKiller.isPresent() && optionalKiller.get().getId().equals(e.getPlayer().getUniqueId()))
                            e.getPlayer().openInventory(plugin.makePerkList(true, 0));
                        else
                            e.getPlayer().openInventory(plugin.makePerkList(false, 0));
                    }
                    case TRAPPED_CHEST -> e.getPlayer().openInventory(makeTeamChangeInventory());
                    case RED_WOOL, GREEN_WOOL -> e.getPlayer().openInventory(makeReadyInventory());
                    default -> {
                        // No action is necessary
                    }
                }
            } else if (trial.getInProgress()) {
                DbmPlayerImpl player;
                Optional<SpigotSurvivor> optionalSurvivor = trial.getSpigotSurvivors().stream().filter(s -> s.getId().equals(e.getPlayer().getUniqueId())).findFirst();
                boolean isSurvivor = false;
                if (optionalSurvivor.isPresent()) {
                    var survivor = optionalSurvivor.get();
                    if (EnumSet.of(Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK).contains(e.getAction())) {
                        boolean used = useItem(survivor);
                        if (!used && e.getHand() == EquipmentSlot.OFF_HAND) {
                            startSelfHeal(survivor, e.getPlayer());
                            return;
                        }
                    }
                    if (!optionalSurvivor.get().canInteract())
                        return;
                    player = optionalSurvivor.get();
                    isSurvivor = true;
                } else {
                    Optional<SpigotKiller> optionalKiller = trial.getSpigotKiller();
                    if (optionalKiller.isPresent() && optionalKiller.get().getId().equals(e.getPlayer().getUniqueId())) {
                        player = optionalKiller.get();
                        if ((e.getClickedBlock() == null || trial.getArena().getInteractable(SpigotConverter.getInstance().toBlockCoordinate(e.getClickedBlock())).isEmpty())
                                && e.getHand() == EquipmentSlot.OFF_HAND && e.getPlayer().getInventory().getItemInOffHand().getItemMeta() != null
                                && e.getPlayer().getInventory().getItemInOffHand().getItemMeta().getPersistentDataContainer().has(plugin.getWeaponKey())
                                && SpigotConverter.getInstance().toInteraction(e.getAction()) == InteractionType.RIGHT_CLICK) {
                            ((KillerImpl)player).startLunge();
                        }
                    }
                    else
                        player = null;
                }
                if (player == null || e.getHand() == EquipmentSlot.OFF_HAND || (player instanceof Survivor s && !s.getHealth().getState().isInGame()))
                    return;
                if (e.hasBlock() && e.getClickedBlock() != null && e.getHand() != EquipmentSlot.OFF_HAND) {
                    Block block = e.getClickedBlock();

                    // Pallet throw
                    if (CoreGameRule.getPalletMaterials().containsKey(block.getType()) && isSurvivor) {
                        var pallets = new HashSet<Block>();
                        getPallets(block, pallets, false);
                        SurvivorImpl s = (SurvivorImpl) player;
                        pallets.forEach(trial::addRecoverBlock);
                        pallets.forEach(b -> b.setType(CoreGameRule.getPalletMaterials().get(b.getType())));
                        var palletCoordinates = pallets.stream()
                                .map(SpigotConverter.getInstance()::toBlockCoordinate)
                                .toList();
                        trial.dropPallet(palletCoordinates, s);
                    }

                    Optional<Interactable> optInt = trial.getArena().getInteractable(SpigotConverter.getInstance().toBlockCoordinate(block));
                    if (optInt.isEmpty())
                        return;

                    var interactable = optInt.get();

                    if (player.getLocation().distance(SpigotConverter.getInstance().toBlockCoordinate(e.getClickedBlock()).toPosition()) <= SurvivorImpl.INTERACT_DISTANCE) {
                        interactable.startInteraction(player, SpigotConverter.getInstance().toInteraction(e.getAction()));
                    } else {
                        player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_FARAWAY));
                    }
                }
            }
        } else {
            if (e.hasBlock() && e.getAction() == Action.RIGHT_CLICK_BLOCK && isSign(e.getClickedBlock())) {
                if (!PermissionManager.hasPlayerPermissions(e.getPlayer())) {
                    e.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
                    return;
                }
                Optional<dev.gyongyosi.dbm.spigot.sign.Sign> optSign = SignManager.getInstance(plugin).getSign(e.getClickedBlock());
                if (optSign.isPresent() && PermissionManager.hasPlayerPermissions(e.getPlayer())) {
                    Sign sign = optSign.get();
                    sign.join(e.getPlayer());
                }
            }
        }
    }

    private boolean useItem(Survivor survivor) {
        var optItem = survivor.getItem();
        if (optItem.isPresent()) {
            var item = optItem.get();
            if (item.isUsable() && survivor.isItemInHands()) {
                var event = new ItemInteractionEventImpl(survivor, item);
                survivor.getTrial().runEvent(event);
                if (!event.isCancelled()) {
                    item.getCore().interact();
                    return true;
                }
            }
        }
        return false;
    }

    private void startSelfHeal(Survivor survivor, Player player) {
        var itemStack = player.getInventory().getItemInOffHand();
        if (itemStack.getItemMeta() != null && itemStack.getItemMeta().getPersistentDataContainer().has(plugin.getMelonKey())) {
            survivor.startHeal(survivor);
        }
    }

    private void getPallets(final Block block, final Set<Block> pallets, boolean destroyed) {
        Predicate<Block> condition = destroyed ? (b -> CoreGameRule.getPalletMaterials().containsValue(b.getType()))
                : (b -> CoreGameRule.getPalletMaterials().containsKey(b.getType()));

        if (condition.test(block) && !pallets.contains(block)) {
            pallets.add(block);
            getPallets(block.getLocation().add(1, 0, 0).getBlock(), pallets, destroyed);
            getPallets(block.getLocation().add(-1, 0, 0).getBlock(), pallets, destroyed);
            getPallets(block.getLocation().add(0, 0, 1).getBlock(), pallets, destroyed);
            getPallets(block.getLocation().add(0, 0, -1).getBlock(), pallets, destroyed);
        }
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onInventoryClickEvent(InventoryClickEvent e) {
        List<HumanEntity> viewers = new ArrayList<>(e.getViewers());
        for (HumanEntity p : viewers) {
            if (p instanceof Player pl) {
                Optional<SpigotTrial> optionalGame = plugin.getGame(pl.getUniqueId());
                if (optionalGame.isPresent()) {
                    SpigotTrial g = optionalGame.get();
                    e.setCancelled(true);
                    DbmPlayerImpl player;
                    Optional<Killer> k = g.getKiller();
                    boolean isKiller = k.isPresent() && k.get().getId().equals(pl.getUniqueId());
                    if (isKiller)
                        player = (DbmPlayerImpl) k.get();
                    else
                        player = (DbmPlayerImpl) g.getSurvivors().stream().filter(s -> s.getId().equals(pl.getUniqueId())).findFirst().orElseThrow();
                    if (pl.getOpenInventory().equals(e.getView())) {
                        if (!g.getInProgress() && e.getCurrentItem() != null) {
                            if (e.getCurrentItem().getType() == Material.ENCHANTED_BOOK && e.getCurrentItem().getItemMeta() != null) {
                                try {
                                    var perkClass = (Class<PerkCore>) Class.forName(e.getCurrentItem().getItemMeta().getPersistentDataContainer().get(Objects.requireNonNull(NamespacedKey.fromString("classpath")), PersistentDataType.STRING));
                                    var perk = ReflectionHelper.createPerk(perkClass);
                                    perk.setDbmPlayer(player);
                                    player.addPerk(perk);
                                } catch (ClassNotFoundException ex) {
                                    throw new IllegalStateException(ex);
                                }
                            } else if (e.getCurrentItem().getType() == Material.WHITE_WOOL) {
                                int index = LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PERKLIST).split(" ").length;
                                int page = Integer.parseInt(e.getView().getTitle().split(" ")[index]) - 1;
                                int maxPage = (int) Math.floor(ApiHolder.getApi().getComponentsOfType(PerkCore.class).size() / 27D);
                                switch (e.getSlot()) {
                                    case 27 -> pl.openInventory(plugin.makePerkList(isKiller, 0));
                                    case 30 -> pl.openInventory(plugin.makePerkList(isKiller, page > 1 ? page - 1 : 0));
                                    case 32 -> pl.openInventory(plugin.makePerkList(isKiller, page < maxPage ? page + 1 : maxPage));
                                    case 35 ->
                                            pl.openInventory(plugin.makePerkList(isKiller, maxPage));
                                    default -> throw new IllegalStateException("No action was defined for that slot.");
                                }
                            } else if (e.getCurrentItem().getType() == Material.ENDER_CHEST)
                                joinSurvivor(g, pl);
                            else if (e.getCurrentItem().getType() == Material.DIAMOND_SWORD)
                                joinKiller(g, pl);
                            else if (e.getCurrentItem().getType() == Material.RED_WOOL)
                                player.setReady(false);
                            else if (e.getCurrentItem().getType() == Material.GREEN_WOOL)
                                player.setReady(true);
                        } else {
                            var optMenuProcess = player.getMenuManager().getTopProcess();
                            if (optMenuProcess.isPresent()) {
                                var menu = optMenuProcess.get().getMenu();
                                var optHandler = menu.getMenuClickHandler();
                                if (optHandler.isPresent()) {
                                    MenuClickArgsImpl args = new MenuClickArgsImpl(e.getRawSlot(), ClickType.valueOf(e.getClick().toString()));
                                    optHandler.get().accept(args);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // -------- In Game Events ---------

    @EventHandler
    @SuppressWarnings("unused")
    public void onInventoryMoveEvent(PlayerSwapHandItemsEvent e) {
        if (plugin.getGame(e.getPlayer().getUniqueId()).isPresent()) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onItemDropEvent(PlayerDropItemEvent e) {
        if (plugin.getGame(e.getPlayer().getUniqueId()).isPresent())
            e.setCancelled(true);
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onEntityDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Optional<SpigotTrial> g = plugin.getGame(e.getEntity().getUniqueId());
            if (g.isPresent() && e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK)
                e.setCancelled(true);
        }
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onInventoryCloseEvent(InventoryCloseEvent e) {
        var optPlayer = Cache.getPlayer(e.getPlayer().getUniqueId());
        if (optPlayer.isEmpty())
            return;
        DbmPlayerImpl player = optPlayer.get();
        SpigotTrial trial = (SpigotTrial) player.getTrial();
        if (!trial.getInProgress())
            return;
        ((SpigotMenuManager)player.getMenuManager()).closeInventory();
    }

    private Inventory makeReadyInventory() {
        Inventory inventory = Bukkit.createInventory(null, 9, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_AREYOUREADY));
        ItemStack itemStack = new ItemStack(Material.RED_WOOL);
        ItemMeta im = itemStack.getItemMeta();
        im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_NOTREADY));
        itemStack.setItemMeta(im);
        inventory.setItem(0, itemStack);

        ItemStack itemStack2 = new ItemStack(Material.GREEN_WOOL);
        ItemMeta im2 = itemStack2.getItemMeta();
        im2.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_READY));
        itemStack2.setItemMeta(im2);
        inventory.setItem(8, itemStack2);

        return inventory;
    }

    private Inventory makeTeamChangeInventory() {
        Inventory inventory = Bukkit.createInventory(null, 9, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_CHANGETEAM));
        ItemStack itemStack = new ItemStack(Material.ENDER_CHEST);
        ItemMeta im = itemStack.getItemMeta();
        im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_SURVIVOR));
        itemStack.setItemMeta(im);
        inventory.setItem(0, itemStack);

        ItemStack itemStack2 = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta im2 = itemStack2.getItemMeta();
        im2.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_KILLER));
        itemStack2.setItemMeta(im2);
        inventory.setItem(8, itemStack2);

        return inventory;
    }

    private void joinSurvivor(SpigotTrial trial, Player p) {
        boolean isIn = trial.getSurvivors().stream().anyMatch(s -> s.getId().equals(p.getUniqueId()));
        if (isIn)
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_TEAM_FAIL_SURVIVOR));
        else {
            boolean isKiller = false;
            var optK = trial.getKiller();
            if (optK.isPresent())
                isKiller = optK.get().getId().equals(p.getUniqueId());
            if (isKiller) {
                trial.switchTeam(p);
            }
            p.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_TEAM_SUCCESS_SURVIVOR));
        }
    }

    private void joinKiller(SpigotTrial trial, Player player) {
        var optK = trial.getKiller();
        if (optK.isPresent()) {
            if (optK.get().getId().equals(player.getUniqueId()))
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_TEAM_FAIL_KILLERALREADYYOU));
            else
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_TEAM_FAIL_KILLERALREADYSELECTED));
        } else {
            boolean isSurvivor = trial.getSurvivors().stream().anyMatch(s -> s.getId().equals(player.getUniqueId()));
            if (isSurvivor) {
                trial.switchTeam(player);
                player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_TEAM_SUCCESS_KILLER));
            } else
                throw new IllegalStateException(player.getDisplayName() + " must be a Survivor before trying to switch to Killer.");
        }
    }

    private boolean isSign(Block block) {
        return block.getBlockData() instanceof org.bukkit.block.data.type.Sign || block.getBlockData() instanceof org.bukkit.block.data.type.WallSign;
    }
}
