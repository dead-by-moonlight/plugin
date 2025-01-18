package dev.gyongyosi.dbm.spigot.game.player;

import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.SettingsLoader;
import dev.gyongyosi.dbm.spigot.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import dev.gyongyosi.dbm.spigot.game.player.menu.SpigotMenuManager;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class SpigotKiller extends KillerImpl {
    public static final String DEFAULT_AXE_LORE = """
            §fUse this axe to break dropped pallets.
                        
            "This should cut through any wooden barrier."
            """;
    private static final int ALERT_RANGE = 5;
    private final DbmPlugin plugin;
    private final String displayName;
    private final PlayerInventory inventory;

    public SpigotKiller(DbmPlugin dbmPlugin, UUID uuid, Trial trial) {
        super(dbmPlugin.getLogger(), uuid, trial, SettingsLoader.getOnboardingStatus().isAdvisorEnabled());
        this.plugin = dbmPlugin;
        setMenuManager(new SpigotMenuManager(this));
        Player player = Objects.requireNonNull(Bukkit.getPlayer(getId()));
        this.displayName = player.getDisplayName();
        this.inventory = player.getInventory();
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    protected void sendMsg(Message... message) throws ImplementationException {
        var player = Bukkit.getPlayer(getId());
        if (player == null)
            throw new PlayerNotFoundException(getId());
        player.sendMessage(SpigotConverter.getInstance().toString(message));
    }

    @Override
    protected void sendTle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut) throws ImplementationException {
        var player = Bukkit.getPlayer(getId());
        if (player == null)
            throw new PlayerNotFoundException(getId());
        player.sendTitle(SpigotConverter.getInstance().toString(title), SpigotConverter.getInstance().toString(subtitle), fadeIn, stay, fadeOut);
    }

    @Override
    public Position getLocation() {
        return SpigotConverter.getInstance().toPosition(Objects.requireNonNull(Bukkit.getPlayer(getId())).getLocation());
    }

    @Override
    public boolean teleport(Position position) {
        Player p = Objects.requireNonNull(Bukkit.getPlayer(getId()));
        return p.teleport(SpigotConverter.getInstance().toLocation(position));
    }

    @Override
    public void setSpeedBoost(double v) {
        PlayerUtil.setBoost(plugin, this, v);
    }

    @Override
    protected void showStunEffect(int duration) throws ImplementationException {
        Player player = Bukkit.getPlayer(getId());
        if (player == null)
            throw new PlayerNotFoundException(getId());
        player.removePotionEffect(PotionEffectType.SLOWNESS);
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration, 100));
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, duration + 20, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, duration, 100));
        Map<String, Object> pars = new HashMap<>();
        pars.put("duration", duration);
        player.sendMessage(LanguageManager.getInstance().substituteToString(SpigotLanguageTextEnum.KILLER_STUNNED, pars));
    }

    @Override
    protected void setLunging(boolean value) throws ImplementationException {
        var p = Bukkit.getPlayer(getId());
        if (p == null)
            throw new PlayerNotFoundException(getId());
        if (value) {
            p.setWalkSpeed(SpigotTrial.KILLER_LUNGE_MOVEMENT_SPEED);
        } else {
            p.setWalkSpeed(SpigotTrial.KILLER_MOVEMENT_SPEED);
        }
    }

    @Override
    protected void stunRemovePassenger() throws ImplementationException {
        Player player = Bukkit.getPlayer(getId());
        if (player == null)
            throw new PlayerNotFoundException(getId());
        getTrial().getSurvivors().stream()
                .filter(surv -> surv.getId().equals(player.getPassengers().getFirst().getUniqueId()))
                .findFirst().ifPresent(s -> {
                    ((Player) player.getPassengers().getFirst()).removePotionEffect(PotionEffectType.SLOWNESS);
                    removeCarryingSurvivor();
                    Objects.requireNonNull(Bukkit.getPlayer(s.getId())).leaveVehicle();
                    SurvivorImpl si = (SurvivorImpl) s;
                    si.getHealth().setInjured(false);
                    si.teleport(getLocation());
                });
    }

    @Override
    protected void showAttackEffect(int duration) throws ImplementationException {
        Player player = Bukkit.getPlayer(getId());
        if (player == null)
            throw new PlayerNotFoundException(getId());
        player.removePotionEffect(PotionEffectType.SLOWNESS);
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration, 4));
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, duration + 20, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, duration, 100));
    }

    @Override
    protected void alertEffectTick(Toggleable toggleable, Position position) throws ImplementationException {
        var turnedOff = false;
        Location location = SpigotConverter.getInstance().toLocation(getLocation());
        Location locationTo = SpigotConverter.getInstance().toLocation(position);
        if (location.distance(location) > ALERT_RANGE) {
            Vector target = locationTo.clone().toVector();
            var distance = (int) Math.floor(locationTo.distance(locationTo));
            location.setDirection(target.subtract(location.toVector()));
            Vector increase = location.getDirection();
            Particle.DustOptions o = new Particle.DustOptions(Color.RED, 3);
            Location loc = location.clone();
            int i = 0;
            int current = alertMap.get(toggleable);
            var isError = false;
            while (i < current && loc.distance(locationTo) > 1) {
                loc = location.add(increase);
                var player = Bukkit.getPlayer(getId());
                if (player == null) {
                    isError = true;
                    break;
                }
                player.spawnParticle(Particle.DUST, loc, 1, o);
                for (Survivor s : getTrial().getSurvivorsWithState(HealthStateEnum.ESCAPED, HealthStateEnum.DEAD)) {
                    var spectator = Bukkit.getPlayer(s.getId());
                    if (spectator != null) {
                        spectator.spawnParticle(Particle.DUST, loc, 1, o);
                    }
                }
                i++;
            }
            current++;
            alertMap.put(toggleable, current);
            if (current == distance || isError)
                turnedOff = true;
            if (isError)
                throw new PlayerNotFoundException(getId());
        } else
            turnedOff = true;

        if (turnedOff) {
            toggleable.off();
            alertMap.remove(toggleable);
        }
    }

    @Override
    protected void setSurvivorOnKiller(SurvivorImpl survivorImpl) throws ImplementationException {
        var player = Bukkit.getPlayer(getId());
        var survPlayer = Bukkit.getPlayer(survivorImpl.getId());
        if (player == null || survPlayer == null)
            throw new PlayerNotFoundException(getId(), survivorImpl.getId());
        player.addPassenger(survPlayer);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 1));
    }

    @Override
    public void updateBars() {
        Player p = Objects.requireNonNull(Bukkit.getPlayer(getId()));
        p.setSaturation(1.5f);
        p.setFoodLevel(6);
        p.setHealth(20);
    }

    @Override
    public void setReady(boolean ready) {
        super.setReady(ready);
        ItemStack item;
        ItemMeta im;
        if (ready) {
            item = new ItemStack(Material.GREEN_WOOL);
            im = Objects.requireNonNull(item.getItemMeta());
            im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_READY));
        } else {
            item = new ItemStack(Material.RED_WOOL);
            im = Objects.requireNonNull(item.getItemMeta());
            im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_NOTREADY));
        }
        item.setItemMeta(im);
        inventory.setItem(8, item);
    }

    @Override
    protected void dropSurvivor() throws ImplementationException {
        var optS = getCarrying();
        if (optS.isPresent()) {
            var survivor = optS.get();
            var player = Bukkit.getPlayer(survivor.getId());
            if (player == null)
                throw new PlayerNotFoundException(survivor.getId());
            player.leaveVehicle();
        }
    }

    @Override
    protected void updatePerkItems() throws ImplementationException {
        PlayerUtil.updatePerkItems(this);
    }

    @Override
    public void cleanUp() {
        super.cleanUp();
        alertMap.clear();
    }
}
