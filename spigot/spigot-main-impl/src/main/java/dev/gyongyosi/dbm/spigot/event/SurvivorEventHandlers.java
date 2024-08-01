package dev.gyongyosi.dbm.spigot.event;

import dev.gyongyosi.dbm.api.game.ExitGate;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.event.player.survivor.FallSlowEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SurvivorEscapedEventImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import dev.gyongyosi.dbm.spigot.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.type.Fence;
import org.bukkit.block.data.type.Gate;
import org.bukkit.block.data.type.Slab;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityToggleSwimEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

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

        if (!game.getInProgress() || !survivor.getHealth().getState().isInGame())
            return;

        addMetWith(game, survivor);

        Location l = p.getLocation();
        survivor.setSprinting(p.isSprinting());
        survivor.updateBars();
        if (survivor.getHealth().getState() == HealthStateEnum.ON_HOOK)
            e.setCancelled(true);
        // TODO: test without isOnGround

        if (p.isSprinting() && p.isOnGround() && game.getInProgress()
                && (survivor.getHealth().getState() == HealthStateEnum.HEALTHY ||
                survivor.getHealth().getState() == HealthStateEnum.INJURED ||
                survivor.getHealth().getState() == HealthStateEnum.DEEP_WOUND)) {
            new ScratchMark(game, l, survivor.getScratchMarkDuration()).on();
        }

        addMetWith(game, survivor);
        if (game.getExitGatesPowered()) {
            for (ExitGate gate : game.getArena().getExitGateList()) {
                if (gate.getIsOpen()) {
                    var bottomLeft = gate.getBottomLeft();
                    var topRight = gate.getTopRight();
                    if (plugin.isInRow(SpigotConverter.getInstance().toPosition(e.getTo()), bottomLeft, topRight) &&
                            survivor.getHealth().getState() != HealthStateEnum.ESCAPED && survivor.getHealth().getState() != HealthStateEnum.DEAD) {
                        survivor.escape(EscapeReasonEnum.EXIT_GATE);
                        return;
                    }
                }
            }
        }

        var hatchList = game.getArena().getWorldObjectsOfType(Hatch.class);
        // HATCH
        WorldObject<Hatch> hatch = !hatchList.isEmpty() ? game.getArena().getWorldObjectsOfType(Hatch.class).get(0) : null;
        if (hatch != null && hatch.getCore().isOpen()) {
            Location below = SpigotConverter.getInstance().toLocation(hatch.getBlockCoordinate()).clone();
            below.add(0, -2, 0);
            if (Objects.requireNonNull(e.getTo()).getBlock().getLocation().distance(below) <= 0.05 &&
                survivor.getHealth().getState() != HealthStateEnum.ESCAPED && survivor.getHealth().getState() != HealthStateEnum.DEAD) {
                game.runEvent(new SurvivorEscapedEventImpl(survivor, EscapeReasonEnum.HATCH));
                survivor.addPoints(PointCategoryEnum.OBJECTIVES, 2500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HATCHESCAPE), true);
                survivor.escape(EscapeReasonEnum.HATCH);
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
    public void onPlayerInteractAtEvent(PlayerInteractAtEntityEvent e) {
        Player p = e.getPlayer();
        if (e.getHand() == EquipmentSlot.OFF_HAND)
            return;
        Optional<SpigotGame> optionalGame = plugin.getGame(p.getUniqueId());
        if (optionalGame.isEmpty())
            return;
        SpigotGame g = optionalGame.get();
        if (e.getRightClicked() instanceof Player p2 && g.getInProgress()) {
            optionalGame = plugin.getGame(p2.getUniqueId());
            if (optionalGame.isEmpty())
                return;
            SpigotGame g2 = optionalGame.get();
            if (g.equals(g2) && g.getInProgress()) {
                Optional<SpigotSurvivor> optionalSurvivor1 = g.getSpigotSurvivors().stream().filter(s -> s.getId().equals(p.getUniqueId())).findFirst();
                Optional<SpigotSurvivor> optionalSurvivor2 = g.getSpigotSurvivors().stream().filter(s -> s.getId().equals(p2.getUniqueId())).findFirst();
                if (optionalSurvivor1.isPresent() && optionalSurvivor2.isPresent()) {
                    SurvivorImpl s = optionalSurvivor1.get();
                    SurvivorImpl s2 = optionalSurvivor2.get();
                    if (s.getHealth().getState().isInGame() && s2.getHealth().getState().isInGame())
                        s.startHeal(s2);
                }
            }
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
        var survivor = optS.get();
        var killer = optK.get();
        if (!(survivor instanceof SurvivorImpl survivorImpl) || !(killer instanceof KillerImpl killerImpl) ||
                !survivorImpl.getGame().equals(killerImpl.getGame()) || !survivorImpl.getHealth().getState().isInGame()) {
            e.setCancelled(true);
            return;
        }
        if (!survivorImpl.getGame().getInProgress()) {
            e.setCancelled(true);
            return;
        }
        if (!isValidHit(damager, damagee)) {
            e.setCancelled(true);
            killerImpl.missedAttack();
            return;
        }
        if (killerImpl.isAttackCooldown()) {
            damager.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_HITCOOLDOWN));
            e.setCancelled(true);
            return;
        }
        if (survivorImpl.getHealth().getState() != HealthStateEnum.HEALTHY && survivorImpl.getHealth().getState() != HealthStateEnum.INJURED
                && survivorImpl.getHealth().getState() != HealthStateEnum.DEEP_WOUND) {
            if (survivorImpl.getHealth().getState() == HealthStateEnum.DYING)
                damager.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_TIP_DOWNED));
            if (survivorImpl.getHealth().getState() == HealthStateEnum.ON_HOOK)
                damager.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_TIP_HOOKED));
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
                Bukkit.getPlayer(survivorImpl.getId()).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, event.getDuration(), event.getAmplifier()));
            }
        }
    }

    @EventHandler
    public void onPlayerLeaveVehicle(EntityDismountEvent e) {
        if (e.getDismounted() instanceof Player kPlayer && e.getEntity() instanceof Player sPlayer) {
            var optK = Cache.getPlayer(kPlayer.getUniqueId());
            var optS = Cache.getPlayer(sPlayer.getUniqueId());
            if (optK.isEmpty() || optS.isEmpty() || !(optS.get() instanceof Survivor s) || !(optK.get() instanceof Killer k))
                return;
            var optCarry = k.getCarrying();
            if (optCarry.isPresent() && optCarry.get().equals(s) && s.getHealth().getState() == HealthStateEnum.ON_KILLER) {
                e.setCancelled(true);
                s.startHeal(s);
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
            if (o.get() instanceof SurvivorImpl survivorImpl && survivorImpl.getHealth().getState() == HealthStateEnum.DYING) {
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
        if (o.get() instanceof SurvivorImpl survivorImpl && survivorImpl.getHealth().getState() == HealthStateEnum.ON_HOOK) {
            // When this event is fired, the player has only notified the server of a sneak change attempt, the player
            // is not yet sneaking
            if (!player.isSneaking())
                survivorImpl.startHeal(survivorImpl);
            else
                survivorImpl.stopHealers();
        }
    }

    private boolean isValidHit(Player killer, Player survivor) {
        Location sLoc = survivor.getLocation();
        Location kLoc = killer.getLocation();
        if (sLoc.distance(kLoc) < 1)
            return true;
        else if (sLoc.distance(kLoc) > 2.7) {
            killer.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_FARAWAY));
            return false;
        }
        for (int i = 1; i < 3; i++) {
            Vector originalV = sLoc.toVector().subtract(kLoc.clone().add(0, i, 0).toVector());
            Vector v = originalV.clone().normalize().multiply(0.1);
            Vector v2 = v.clone();
            while (v2.length() < originalV.length()) {
                Vector v3 = kLoc.clone().add(0, i, 0).toVector().add(v2);
                Block b = v3.toLocation(killer.getWorld()).getBlock();
                if (b.getType().isSolid() && ((!(b.getBlockData() instanceof Slab slab)) || slab.getType() != Slab.Type.BOTTOM) &&
                        (!(b.getBlockData() instanceof Fence fence) || isFenceBad(fence, kLoc.getYaw())) &&
                        (!(b.getBlockData() instanceof Bisected)) && (!(b.getBlockData() instanceof Gate gate) || !gate.isOpen()) &&
                        (!(b.getBlockData() instanceof Powerable) || b.getType().isOccluding()) && (!(b.getBlockData() instanceof AnaloguePowerable))
                ) {
                    killer.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_BLOCKED));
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
            toggleable.addRunnable(ToggleableEventTypeEnum.TICK, this::tick);
        }

        void on() {
            toggleable.on();
        }

        void tick() {
            if (current < duration) {
                Particle.DustOptions o = new Particle.DustOptions(Color.fromRGB(255 - current * 255 / duration, 0, 0), 2);
                Optional<Killer> killer = game.getKiller();
                if (killer.isPresent()) {
                    var killerPlayer = Bukkit.getPlayer(killer.get().getId());
                    if (killerPlayer != null) {
                        killerPlayer.spawnParticle(Particle.DUST, location, 1, o);
                    }
                }
                for (var s : game.getSurvivorsWithState(HealthStateEnum.ESCAPED, HealthStateEnum.DEAD)) {
                    var spectator = Bukkit.getPlayer(s.getId());
                    if (spectator != null) {
                        spectator.spawnParticle(Particle.DUST, location, 1, o);
                    }
                }
                current += 10;
            } else {
                game.removeToggleable(toggleable);
                toggleable.off();
            }
        }
    }
}
