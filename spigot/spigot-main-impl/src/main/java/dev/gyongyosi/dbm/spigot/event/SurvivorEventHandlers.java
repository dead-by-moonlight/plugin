package dev.gyongyosi.dbm.spigot.event;

import dev.gyongyosi.dbm.api.game.ExitGate;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.Point3D;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.event.player.survivor.FallSlowEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SurvivorEscapedEventImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.player.hitbox.*;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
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
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.Powerable;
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

import java.util.*;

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

        SpigotTrial trial = (SpigotTrial) player.getTrial();

        if (!trial.getInProgress() || !survivor.getHealth().getState().isInGame())
            return;

        addMetWith(trial, survivor);

        Location l = p.getLocation();
        survivor.setSprinting(p.isSprinting());
        survivor.updateBars();
        if (survivor.getHealth().getState() == HealthStateEnum.ON_HOOK)
            e.setCancelled(true);
        // TODO: test without isOnGround

        if (p.isSprinting() && p.isOnGround() && trial.getInProgress()
                && (survivor.getHealth().getState() == HealthStateEnum.HEALTHY ||
                survivor.getHealth().getState() == HealthStateEnum.INJURED ||
                survivor.getHealth().getState() == HealthStateEnum.DEEP_WOUND)) {
            new ScratchMark(trial, l, survivor.getScratchMarkDuration()).on();
        }

        addMetWith(trial, survivor);
        if (trial.getExitGatesPowered()) {
            for (ExitGate gate : trial.getArena().getExitGateList()) {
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

        var hatchList = trial.getArena().getWorldObjectsOfType(Hatch.class);
        // HATCH
        WorldObject<Hatch> hatch = !hatchList.isEmpty() ? trial.getArena().getWorldObjectsOfType(Hatch.class).get(0) : null;
        if (hatch != null && hatch.getCore().isOpen()) {
            Location below = SpigotConverter.getInstance().toLocation(hatch.getBlockCoordinate()).clone();
            below.add(0, -2, 0);
            if (Objects.requireNonNull(e.getTo()).getBlock().getLocation().distance(below) <= 0.05 &&
                survivor.getHealth().getState() != HealthStateEnum.ESCAPED && survivor.getHealth().getState() != HealthStateEnum.DEAD) {
                trial.runEvent(new SurvivorEscapedEventImpl(survivor, EscapeReasonEnum.HATCH));
                survivor.addPoints(PointCategoryEnum.OBJECTIVES, 2500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HATCHESCAPE), true);
                survivor.escape(EscapeReasonEnum.HATCH);
            }
        }

        // CLOSE INVENTORY
        if (e.getFrom().distance(e.getTo()) > 0.01) {
            survivor.stopHealers();
        }
    }

    private void addMetWith(SpigotTrial trial, SpigotSurvivor survivor) {
        var notMetWithEveryone = trial.getHasNotMetWithEveryone();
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
        Optional<SpigotTrial> optionalGame = plugin.getGame(p.getUniqueId());
        if (optionalGame.isEmpty())
            return;
        SpigotTrial g = optionalGame.get();
        if (e.getRightClicked() instanceof Player p2 && g.getInProgress()) {
            optionalGame = plugin.getGame(p2.getUniqueId());
            if (optionalGame.isEmpty())
                return;
            SpigotTrial g2 = optionalGame.get();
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
                !survivorImpl.getTrial().equals(killerImpl.getTrial()) || !survivorImpl.getHealth().getState().isInGame()) {
            e.setCancelled(true);
            return;
        }
        if (!survivorImpl.getTrial().getInProgress()) {
            e.setCancelled(true);
            return;
        }
        var attackType = killerImpl.isLunging() ? AttackTypeEnum.LUNGE : AttackTypeEnum.QUICK;
        if (!isValidHit(damager, damagee, attackType)) {
            e.setCancelled(true);
            killerImpl.missedAttack(attackType);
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
            survivorImpl.getTrial().runEvent(event);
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

    private boolean isValidHit(Player killer, Player survivor, AttackTypeEnum attackType) {
        Location sLoc = survivor.getLocation();
        Location kLoc = killer.getLocation();
        double range;
        if (attackType == AttackTypeEnum.QUICK)
            range = 1.3;
        else
            range = 10;
        if (sLoc.distance(kLoc) <= 1.3)
            return true;
        else if (sLoc.distance(kLoc) > range) {
            killer.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_FARAWAY));
            return false;
        }
        var points = LineOfSightCalculator.calculateLineOfSight(SpigotConverter.getInstance().toPosition(kLoc), SpigotConverter.getInstance().toPosition(sLoc), killer.isSneaking(), 0.25);
        var blockingBlock = points.stream()
                .filter(p -> isBlockBlocking(
                        new Location(kLoc.getWorld(), p.getX().doubleValue(), p.getY().doubleValue(), p.getZ().doubleValue()).getBlock(),
                        p, kLoc.getYaw()))
                .findFirst();
        if (blockingBlock.isPresent()) {
            var p = blockingBlock.get();
            killer.sendMessage("This block is blocking your path: " + p);
            killer.sendMessage("Block: " + new Location(kLoc.getWorld(), p.getX().doubleValue(), p.getY().doubleValue(), p.getZ().doubleValue()).getBlock());

            killer.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_BLOCKED));
            return false;
        }

        return true;
    }

    private boolean isBlockBlocking(Block b, Point3D point, double yaw) {
        if (!b.getType().isSolid()) {
            return false;
        }
        if (b.getBlockData() instanceof AnaloguePowerable || b.getBlockData() instanceof Bisected) {
            return false;
        }
        if (b.getBlockData() instanceof MultipleFacing facing) {
            return areAttackFacingsDisallowed(facing.getFaces().stream().toList(), getFace(yaw), QuadrantEnum.fromPoint3D(point));
        }
        if (b.getBlockData() instanceof Slab slab) {
            if (slab.getType() == Slab.Type.DOUBLE)
                return true;
            return getType(point.getY().doubleValue()) == slab.getType();
        }
        if (b.getBlockData() instanceof Gate) {
            return true;
        }
        if (b.getBlockData() instanceof Powerable) {
            return b.getType().isOccluding();
        }
        plugin.getLogger().info("No rule defined for " + b.getType() + ", returning true");
        return true;
    }

    private Slab.Type getType(double y) {
        double fractionalPart = y % 1;
        if (fractionalPart >= 0) {
            if (fractionalPart < 0.5)
                return Slab.Type.BOTTOM;
            else
                return Slab.Type.TOP;
        } else {
            if (fractionalPart >= -0.5)
                return Slab.Type.TOP;
            else
                return Slab.Type.BOTTOM;
        }
    }

    private boolean areAttackFacingsDisallowed(List<BlockFace> faces, BlockFace attack, QuadrantEnum quadrant) {
        if (faces.isEmpty())
            return false;

        Set<MultipleFacingDirectionEnum> set = EnumSet.noneOf(MultipleFacingDirectionEnum.class);
        faces.stream().map(face -> MultipleFacingDirectionEnum.valueOf(face.toString()))
                .forEach(set::add);

        return MultipleFacingHitCalculator.isBlocked(set, MultipleFacingAttackDirectionEnum.valueOf("TOWARDS_" + attack.toString()), quadrant);

    }

    private BlockFace getFace(double yaw) {
        if (-22.5 <= yaw && yaw <= 22.5) {
            return BlockFace.SOUTH;
        } else if (22.5 < yaw && yaw < 67.5) {
            return BlockFace.SOUTH_WEST;
        } else if (67.5 <= yaw && yaw <= 112.5) {
            return BlockFace.WEST;
        } else if (112.5 < yaw && yaw < 157.5) {
            return BlockFace.NORTH_WEST;
        } else if (-67.5 < yaw && yaw < -22.5) {
            return BlockFace.SOUTH_EAST;
        } else if (-112.5 <= yaw && yaw <= -67.5) {
            return BlockFace.EAST;
        } else if (-157.5 < yaw && yaw < -112.5) {
            return BlockFace.NORTH_EAST;
        } else {
            return BlockFace.NORTH;
        }
    }

    private class ScratchMark {
        private final SpigotTrial trial;
        private final Location location;
        private final int duration;
        private final Toggleable toggleable;
        private int current = 0;

        ScratchMark(SpigotTrial trial, Location location, int duration) {
            this.trial = trial;
            this.location = location;
            this.duration = duration;
            this.toggleable = this.trial.createToggleableTimer(5, 20);
            toggleable.addRunnable(ToggleableEventTypeEnum.TICK, this::tick);
        }

        void on() {
            toggleable.on();
        }

        void tick() {
            if (current < duration) {
                Particle.DustOptions o = new Particle.DustOptions(Color.fromRGB(255 - current * 255 / duration, 0, 0), 2);
                Optional<Killer> killer = trial.getKiller();
                if (killer.isPresent()) {
                    var killerPlayer = Bukkit.getPlayer(killer.get().getId());
                    if (killerPlayer != null) {
                        killerPlayer.spawnParticle(Particle.DUST, location, 1, o);
                    }
                }
                for (var s : trial.getSurvivorsWithState(HealthStateEnum.ESCAPED, HealthStateEnum.DEAD)) {
                    var spectator = Bukkit.getPlayer(s.getId());
                    if (spectator != null) {
                        spectator.spawnParticle(Particle.DUST, location, 1, o);
                    }
                }
                current += 10;
            } else {
                trial.removeToggleable(toggleable);
                toggleable.off();
            }
        }
    }
}
