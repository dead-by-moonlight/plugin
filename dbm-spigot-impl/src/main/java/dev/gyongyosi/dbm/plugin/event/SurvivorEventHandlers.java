package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.api.interfaces.game.ExitGate;
import dev.gyongyosi.dbm.api.interfaces.game.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.EscapeMethodEnum;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import dev.gyongyosi.dbm.main.event.player.survivor.FallSlowEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SurvivorEscapedEventImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.type.Fence;
import org.bukkit.block.data.type.Gate;
import org.bukkit.block.data.type.Slab;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityToggleSwimEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.spigotmc.event.entity.EntityDismountEvent;

import java.util.Objects;
import java.util.Optional;

public final class SurvivorEventHandlers implements Listener {
    private final DbmPlugin plugin;

    public SurvivorEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        var optPl = Cache.getPlayer(p.getUniqueId());
        if (optPl.isEmpty())
            return;
        DbmPlayerImpl player = optPl.get();
        if (!(player instanceof SpigotSurvivor survivor))
            return;

        SpigotGame game = (SpigotGame) player.getGame();

        if (!game.getInProgress() || survivor.getHealth().getState() == HealthStateEnum.DEAD || survivor.getHealth().getState() == HealthStateEnum.ESCAPED)
            return;

        addMetWith(game, survivor);

        Location l = p.getLocation();
        survivor.setIsSprinting(p.isSprinting());
        survivor.updateBars();
        if (survivor.getHealth().getState() == HealthStateEnum.ON_HOOK)
            e.setCancelled(true);
        // TODO: test without isOnGround
        if (p.isSprinting() && p.isOnGround() && game.getInProgress() && (survivor.getHealth().getState() == HealthStateEnum.HEALTHY || survivor.getHealth().getState() == HealthStateEnum.INJURED)) {
            new ScratchMark(game, l, survivor.getScratchMarkDuration()).on();
        }

        addMetWith(game, survivor);
        if (game.getExitGatesPowered()) {
            for (ExitGate gate : game.getArena().getExitGateList()) {
                if (gate.getIsOpen()) {
                    var bottomLeft = gate.getBottomLeft();
                    var topRight = gate.getTopRight();
                    if (plugin.isInRow(ConvertUtil.toPosition(e.getTo()), bottomLeft, topRight)) {
                        if (survivor.getHealth().getState() != HealthStateEnum.ESCAPED && survivor.getHealth().getState() != HealthStateEnum.DEAD) {
                            survivor.escape(EscapeMethodEnum.EXIT_GATE);
                            return;
                        }
                    }
                }
            }
        }

        var hatchList = game.getArena().getWorldObjectsOfType(Hatch.class);
        // HATCH
        WorldObject<Hatch> hatch = !hatchList.isEmpty() ? game.getArena().getWorldObjectsOfType(Hatch.class).get(0) : null;
        if (hatch != null) {
            if (hatch.getCore().isOpen()) {
                Location below = ConvertUtil.toLocation(hatch.getBlockCoordinate()).clone();
                below.add(0, -2, 0);
                if (Objects.requireNonNull(e.getTo()).getBlock().getLocation().distance(below) <= 0.05) {
                    if (survivor.getHealth().getState() != HealthStateEnum.ESCAPED && survivor.getHealth().getState() != HealthStateEnum.DEAD) {
                        game.runEvent(new SurvivorEscapedEventImpl(survivor, EscapeMethodEnum.HATCH));
                        survivor.addPoints(PointCategoryEnum.OBJECTIVES, 2500, LanguageManager.getString(LanguageTextEnum.POINTS_HATCHESCAPE), true);
                        survivor.escape(EscapeMethodEnum.HATCH);
                    }
                }
            }
        }

        // CLOSE INVENTORY
        if (e.getFrom().distance(e.getTo()) > 0.01) {
            survivor.stopHealers();
        }
    }

    private void addMetWith(SpigotGame game, SpigotSurvivor survivor) {
        var notMetWithEveryone = game.getHasNotMetWithEveryone();
        for (SurvivorImpl s1 : notMetWithEveryone) {
            if (!s1.equals(survivor) && survivor.getLocation().distance(s1.getLocation()) < 7) {
                survivor.addMetWith(s1);
                s1.addMetWith(survivor);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        Optional<SpigotGame> optionalGame = plugin.getGame(p.getUniqueId());
        if (optionalGame.isEmpty())
            return;
        SpigotGame g = optionalGame.get();
        if (g.getInProgress()) {
            Optional<SpigotSurvivor> optionalSurvivor = g.getSpigotSurvivors().stream().filter(s -> s.getId().equals(p.getUniqueId())).findFirst();
            if (optionalSurvivor.isEmpty())
                return;
            SurvivorImpl s = optionalSurvivor.get();
            // TODO Self heal
            /*
            if (e.hasItem()) {
                if ((Objects.requireNonNull(e.getItem()).getType() == Material.GLISTERING_MELON_SLICE || (s.isHoldingItem() && s.getItem().isPresent() && s.getItem().get().allowsSelfHeal()) && !s.getItem().get().isBroken()) && s.getState() != HealthStateEnum.ON_HOOK && s.getState() != HealthStateEnum.HealthStateEnumY) {
                    AccessorSurvivor.getInstance().startHeal(s, s);
                }
            }
             */
        }
    }

    @EventHandler
    public void onPlayerInteractAtEvent(PlayerInteractAtEntityEvent e) {
        Player p = e.getPlayer();
        Optional<SpigotGame> optionalGame = plugin.getGame(p.getUniqueId());
        if (optionalGame.isEmpty())
            return;
        SpigotGame g = optionalGame.get();
        if (e.getRightClicked() instanceof Player p2 && g.getInProgress()) {
            optionalGame = plugin.getGame(p2.getUniqueId());
            if (optionalGame.isEmpty())
                return;
            SpigotGame g2 = optionalGame.get();
            if (g.equals(g2)) {
                if (g.getInProgress()) {
                    Optional<SpigotSurvivor> optionalSurvivor1 = g.getSpigotSurvivors().stream().filter(s -> s.getId().equals(p.getUniqueId())).findFirst();
                    Optional<SpigotSurvivor> optionalSurvivor2 = g.getSpigotSurvivors().stream().filter(s -> s.getId().equals(p2.getUniqueId())).findFirst();
                    if (optionalSurvivor1.isPresent() && optionalSurvivor2.isPresent()) {
                        SurvivorImpl s = optionalSurvivor1.get(), s2 = optionalSurvivor2.get();
                        s.startHeal(s2);
                    }
                }
            }
        }
    }
    // TODO

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        HumanEntity p = e.getWhoClicked();
        if (!(p instanceof Player pl))
            return;
        Optional<DbmPlayerImpl> optPlayer = Cache.getPlayer(pl.getUniqueId());
        if (optPlayer.isEmpty() || !(optPlayer.get() instanceof SurvivorImpl))
            return;
        SpigotSurvivor survivor = (SpigotSurvivor) optPlayer.get();
        SpigotGame game = (SpigotGame) survivor.getGame();
        e.setCancelled(true);
        if (pl.getOpenInventory().equals(e.getView())) {
            if (survivor.getSkillCheck().isPresent() && e.getCurrentItem() != null && e.getCurrentItem().getType() == Material.RED_WOOL)
                survivor.clickSkillCheck();
            /*
            // TODO
            else if (e.getCurrentItem() != null){
                List<WorldObject<Chest>> chests = g.getArena().getWorldObjectsOfType(Chest.class);
                Chest chest = null;
                for(Chest c : chests){
                    for(PerkUser pu : c.getInteractingPerkUsers()){
                        if (pu.equals(survivor)) {
                            chest = c;
                            break;
                        }
                    }
                    if (chest != null)
                        break;
                }
                if (chest != null && !chest.getCanBeSearched() && survivor.getSkillCheck() == null){
                    boolean chestHasItem = chest.getItem() != null;
                    if (chestHasItem && (e.getCurrentItem().equals(chest.getItem().getItemStack()) || e.getCurrentItem().equals(pl.getInventory().getItem(0)))){
                        if (pl.getInventory().getItem(0) == null)
                            accessorSurvivor.pickupItem(survivor, chest.removeItem());
                        else {
                            Item item = accessorSurvivor.dropItem(survivor);
                            Item item2 = chest.removeItem();
                            chest.addItem(item);
                            accessorSurvivor.pickupItem(survivor, item2);
                        }
                    }
                    else if (e.getCurrentItem().equals(pl.getInventory().getItem(0)))
                        chest.addItem(accessorSurvivor.dropItem(survivor));
                }
            }
            */
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player damagee && e.getDamager() instanceof Player damager))
            return;
        var optS = Cache.getPlayer(damagee.getUniqueId());
        var optK = Cache.getPlayer(damager.getUniqueId());
        if (optS.isEmpty() || optK.isEmpty())
            return;
        if (!(optS.get() instanceof SurvivorImpl survivorImpl) || !(optK.get() instanceof KillerImpl killerImpl) || !survivorImpl.getGame().equals(killerImpl.getGame())) {
            e.setCancelled(true);
            return;
        }
        if (!isValidHit(damager, damagee)) {
            e.setCancelled(true);
            killerImpl.missedAttack();
            return;
        }
        if (killerImpl.isAttackCooldown()) {
            damager.sendMessage(LanguageManager.getString(SpigotLanguageTextEnum.KILLER_HITCOOLDOWN));
            e.setCancelled(true);
            return;
        }
        if (survivorImpl.getHealth().getState() != HealthStateEnum.HEALTHY && survivorImpl.getHealth().getState() != HealthStateEnum.INJURED) {
            if (survivorImpl.getHealth().getState() == HealthStateEnum.DOWNED)
                damager.sendMessage(LanguageManager.getString(SpigotLanguageTextEnum.KILLER_TIP_DOWNED));
            if (survivorImpl.getHealth().getState() == HealthStateEnum.ON_HOOK)
                damager.sendMessage(LanguageManager.getString(SpigotLanguageTextEnum.KILLER_TIP_HOOKED));
            e.setCancelled(true);
            return;
        }
        e.setDamage(0);
        killerImpl.attack(survivorImpl);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player))
            return;
        var optP = Cache.getPlayer(player.getUniqueId());
        if (optP.isEmpty() || !(optP.get() instanceof SurvivorImpl survivorImpl))
            return;
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL) {
            FallSlowEventImpl event = new FallSlowEventImpl(survivorImpl);
            survivorImpl.getGame().runEvent(event);
            if (event.getAmplifier() > -1 && event.getDuration() > 0 && !event.isCancelled()) {
                Bukkit.getPlayer(survivorImpl.getId()).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, event.getDuration(), event.getAmplifier()));
            }
        }
    }

    @EventHandler
    public void onPlayerLeaveVehicle(EntityDismountEvent e) {
        if (e.getDismounted() instanceof Player kPlayer && e.getEntity() instanceof Player sPlayer) {
            var optK = Cache.getPlayer(kPlayer.getUniqueId());
            var optS = Cache.getPlayer(sPlayer.getUniqueId());
            if (optK.isEmpty() || optS.isEmpty() || !optK.get().equals(optS.get()) || !(optS.get() instanceof SurvivorImpl s) || !(optK.get() instanceof KillerImpl k))
                return;
            if (k.getCarrying().isPresent()) {
                if (s.getHealth().getState() == HealthStateEnum.ON_KILLER) {
                    e.setCancelled(true);
                    // TODO Wiggle
                    //AccessorSurvivor.getInstance().startHeal(s, s);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerToggleSwim(EntityToggleSwimEvent e) {
        if (!e.isSwimming() && e.getEntityType() == EntityType.PLAYER) {
            Player player = (Player) e.getEntity();
            Optional<DbmPlayerImpl> o = Cache.getPlayer(player.getUniqueId());
            if (o.isEmpty())
                return;
            if (o.get() instanceof SurvivorImpl survivorImpl) {
                if (survivorImpl.getHealth().getState() == HealthStateEnum.DOWNED)
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerToggleSneak(PlayerToggleSneakEvent e) {
        Player player = e.getPlayer();
        Optional<DbmPlayerImpl> o = Cache.getPlayer(player.getUniqueId());
        if (o.isEmpty())
            return;
        if (o.get() instanceof SurvivorImpl survivorImpl) {
            if (survivorImpl.getHealth().getState() == HealthStateEnum.ON_HOOK) {
                if (player.isSneaking())
                    survivorImpl.startHeal(survivorImpl);
                else
                    survivorImpl.stopHealers();
            }
        }
    }

    private boolean isValidHit(Player killer, Player survivor) {
        Location sLoc = survivor.getLocation();
        Location kLoc = killer.getLocation();
        if (sLoc.distance(kLoc) < 1)
            return true;
        else if (sLoc.distance(kLoc) > 2.7) {
            killer.sendMessage(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_FARAWAY));
            return false;
        }
        for (int i = 1; i < 3; i++) {
            Vector originalV = sLoc.toVector().subtract(kLoc.clone().add(0, i, 0).toVector());
            Vector v = originalV.clone().normalize().multiply(0.1);
            Vector v2 = v.clone();
            while (v2.length() < originalV.length()) {
                Vector v3 = kLoc.clone().add(0, i, 0).toVector().add(v2);
                Block b = v3.toLocation(killer.getWorld()).getBlock();
                if (b.getType().isSolid() && ((!(b.getBlockData() instanceof Slab)) || ((Slab) b.getBlockData()).getType() != Slab.Type.BOTTOM) &&
                        (!(b.getBlockData() instanceof Fence) || isFenceBad((Fence) b.getBlockData(), kLoc.getYaw())) &&
                        (!(b.getBlockData() instanceof Bisected)) && (!(b.getBlockData() instanceof Gate) || !((Gate) b.getBlockData()).isOpen()) &&
                        (!(b.getBlockData() instanceof Powerable) || b.getType().isOccluding()) && (!(b.getBlockData() instanceof AnaloguePowerable))
                ) {
                    killer.sendMessage(LanguageManager.getString(SpigotLanguageTextEnum.KILLER_BLOCKED));
                    return false;
                }
                v2 = v2.multiply(1.1);
            }
        }

        return true;
    }

    private boolean isFenceBad(Fence fence, float yaw) {
        if (fence.getFaces().size() > 1) {
            if (fence.getFaces().contains(BlockFace.EAST) && fence.getFaces().contains(BlockFace.WEST))
                return true;
            if (fence.getFaces().contains(BlockFace.NORTH) && fence.getFaces().contains(BlockFace.SOUTH))
                return true;
            if ((fence.getFaces().contains(BlockFace.EAST) && fence.getFaces().contains(BlockFace.SOUTH)) || (fence.getFaces().contains(BlockFace.WEST) && fence.getFaces().contains(BlockFace.NORTH)))
                return ((yaw >= 270 && yaw <= 360) || (yaw <= 180 && yaw >= 90));
            if ((fence.getFaces().contains(BlockFace.EAST) && fence.getFaces().contains(BlockFace.NORTH)) || (fence.getFaces().contains(BlockFace.WEST) && fence.getFaces().contains(BlockFace.SOUTH)))
                return ((yaw >= 180 && yaw <= 270) || (yaw <= 90 && yaw >= 0));
        }
        return false;
    }

    private class ScratchMark {
        private final SpigotGame game;
        private final Location location;
        private final int duration;
        private final Toggleable toggleable;
        private int current = 0;

        ScratchMark(SpigotGame game, Location location, int duration) {
            this.game = game;
            this.location = location;
            this.duration = duration;
            this.toggleable = game.createToggleableTimer(5, 20);
            toggleable.addRunnable(TimerEventTypeEnum.TICK, this::tick);
        }

        void on() {
            toggleable.on();
        }

        void tick() {
            if (current < duration) {
                Particle.DustOptions o = new Particle.DustOptions(Color.fromRGB(255 - current * 255 / duration, 0, 0), 2);
                Optional<Killer> killer = game.getKiller();
                killer.ifPresent(value -> Bukkit.getPlayer(value.getId()).spawnParticle(Particle.REDSTONE, location, 1, o));
                // TODO: Add spectators
            /*
            for (Player p : game.getPlayerManager().getSpectators()) {
                p.spawnParticle(Particle.REDSTONE, location, 1, o);
            }*/
                current += 10;
            } else {
                game.removeToggleable(toggleable);
                toggleable.off();
            }
        }
    }
}
