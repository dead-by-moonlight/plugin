package dev.gyongyosi.dbm.plugin.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.Message;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.api.util.reason.AlertReason;
import dev.gyongyosi.dbm.main.event.player.killer.KillerAlertEvent;
import dev.gyongyosi.dbm.main.game.player.AuraImpl;
import dev.gyongyosi.dbm.main.game.player.Killer;
import dev.gyongyosi.dbm.main.util.GameStartTypeEnum;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.timer.BukkitTimer;
import dev.gyongyosi.dbm.plugin.timer.effect.KillerAlertEffect;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class SpigotKiller extends Killer {

    private final String displayName;
    private final DbmPlugin dbmPlugin;
    private final PlayerInventory inventory;

    private Toggleable basicAttackTimer;

    public SpigotKiller(DbmPlugin dbmPlugin, UUID uuid, Game game) {
        super(uuid, game, new AuraImpl(), new BukkitTimer(dbmPlugin, 40));
        this.dbmPlugin = dbmPlugin;
        Player player = Objects.requireNonNull(Bukkit.getPlayer(getId()));
        this.displayName = player.getDisplayName();
        this.inventory = player.getInventory();
        setReady(false);
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public void sendMessage(Message... message) {
        Objects.requireNonNull(Bukkit.getPlayer(getId())).sendMessage(ConvertUtil.toString(message));
    }

    @Override
    public Position getLocation() {
        return ConvertUtil.toPosition(Objects.requireNonNull(Bukkit.getPlayer(getId())).getLocation());
    }

    @Override
    public boolean teleport(Position position) {
        Player p = Objects.requireNonNull(Bukkit.getPlayer(getId()));
        return p.teleport(ConvertUtil.toLocation(position));
    }

    @Override
    public void stun(int duration) {
        Player player = Bukkit.getPlayer(getId());
        if (duration > 0) {
            basicAttackTimer = new BukkitTimer(dbmPlugin, duration);
            basicAttackTimer.on();
            player.removePotionEffect(PotionEffectType.SLOW);
            player.removePotionEffect(PotionEffectType.BLINDNESS);
            player.removePotionEffect(PotionEffectType.SLOW_DIGGING);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, duration, 100));
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, duration + 20, 1));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, duration, 100));
            Map<String, Object> pars = new HashMap<>();
            pars.put("duration", duration);
            player.sendMessage(LanguageManager.substituteToString("core.killer.stunned", pars).orElseThrow());
            if (getCarrying().isPresent()){
                stunRemovePassenger(player);
            }
        }
    }

    @Override
    protected void showAlertEffect(Position position) {
        dbmPlugin.getGame(getId()).orElseThrow().showEffect(new KillerAlertEffect(dbmPlugin, this, position));

    }

    private void stunRemovePassenger(Player killerPlayer) {
        getGame().getSurvivors().stream()
                .filter(surv -> surv.getId().equals(killerPlayer.getPassengers().get(0).getUniqueId()))
                .findFirst().ifPresent(s -> {
            killerPlayer.removePotionEffect(PotionEffectType.SLOW);
            removeCarryingSurvivor();
            Bukkit.getPlayer(s.getId()).leaveVehicle();
            // TODO:
            //s.setInjured(false);
            //clearHookAuras();
        });
    }

    @Override
    public void setReady(boolean ready) {
        super.setReady(ready);
        ItemStack item;
        ItemMeta im;
        if (ready) {
            item = new ItemStack(Material.GREEN_WOOL);
            im = item.getItemMeta();
            im.setDisplayName(LanguageHelper.getString("core.players.ready"));
        } else {
            item = new ItemStack(Material.RED_WOOL);
            im = item.getItemMeta();
            im.setDisplayName(LanguageHelper.getString("core.players.notReady"));
        }
        item.setItemMeta(im);
        inventory.setItem(8, item);
        ((SpigotGame)getGame()).start(GameStartTypeEnum.READY);
    }
}
