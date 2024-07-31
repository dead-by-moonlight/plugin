package dev.gyongyosi.dbm.plugin.game.player;

import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.helper.spigot.util.ConvertUtil;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetKillerTerrorRadiusEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.HealthImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.plugin.game.SpigotSkillCheck;
import dev.gyongyosi.dbm.plugin.game.player.menu.SpigotMenuManager;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.PlayerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class SpigotSurvivor extends SurvivorImpl {
    private final DbmPlugin plugin;
    private final String displayName;
    private final PlayerInventory inventory;

    public SpigotSurvivor(DbmPlugin dbmPlugin, UUID uuid, Game game) {
        super(dbmPlugin.getLogger(), uuid, game);
        this.plugin = dbmPlugin;
        setMenuManager(new SpigotMenuManager(this));
        var player = Objects.requireNonNull(Bukkit.getPlayer(uuid));
        this.displayName = player.getDisplayName();
        this.inventory = player.getInventory();
        setHealth(new SpigotHealth(this, dbmPlugin));
    }

    @Override
    public void updateBars() {
        Player p = Objects.requireNonNull(Bukkit.getPlayer(getId()));
        int bleedOutProgressFoodLevel = Math.round((getHealth().getBleedOutProgress() + 0.0f) / HealthImpl.START_BLEED_OUT_VALUE * 17);
        switch (getHealth().getState()) {
            case DYING, ON_KILLER -> {
                p.setSaturation(0f);
                p.setFoodLevel(bleedOutProgressFoodLevel);
            }
            case DEEP_WOUND -> {
                p.setSaturation(0f);
                int deepWoundFoodLevel = Math.round(13 * ((getHealth().getDeepWoundTimeLeft() + 0.0f) / HealthImpl.START_DEEP_WOUND_TIME)) + 7;
                p.setFoodLevel(deepWoundFoodLevel);
            }
            default -> {
                p.setSaturation(1.5f);
                p.setFoodLevel(Math.max(7, bleedOutProgressFoodLevel));
            }
        }
        if (!EnumSet.of(HealthStateEnum.ON_HOOK, HealthStateEnum.HEALTHY, HealthStateEnum.DEAD, HealthStateEnum.ESCAPED).contains(getHealth().getState()))
            updateHealthBar(p, getHealth().getHealProgress(), getHealth().getMaxHealProgress());
        else if (EnumSet.of(HealthStateEnum.HEALTHY, HealthStateEnum.ESCAPED).contains(getHealth().getState()))
            updateHealthBar(p, 1, 1);
        if (getGame().getKiller().isPresent())
            updateXpBar(p);
    }

    private void updateHealthBar(Player player, double healthProgress, int maxProgress) {
        double progress = ((healthProgress + 2) / (maxProgress + 2)) * 20;
        if (progress > 19f && progress < 20f)
            player.setHealth(19);
        else
            player.setHealth(progress);
    }

    private void updateXpBar(Player player) {
        Optional<Killer> optionalKiller = getGame().getKiller();
        if (optionalKiller.isPresent()) {
            Killer killer = optionalKiller.get();
            float distance = (float) getLocation().distance(killer.getLocation());
            GetKillerTerrorRadiusEventImpl event = new GetKillerTerrorRadiusEventImpl(killer);
            getGame().runEvent(event);
            double terrorRadius = event.calculateResult();
            if (distance <= terrorRadius) {
                player.setExp((float) ((terrorRadius - distance) / terrorRadius));
            } else
                player.setExp(0);
        }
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
        player.sendMessage(ConvertUtil.toString(message));
    }

    @Override
    protected void sendTle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut) throws ImplementationException {
        var player = Bukkit.getPlayer(getId());
        if (player == null)
            throw new PlayerNotFoundException(getId());
        player.sendTitle(ConvertUtil.toString(title), ConvertUtil.toString(subtitle), fadeIn, stay, fadeOut);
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
    public void setSpeedBoost(double v) {
        PlayerUtil.setBoost(this, v);
    }

    @Override
    public boolean isItemInHands() {
        var player = Bukkit.getPlayer(getId());
        if (player == null)
            return false;
        return item != null && player.getInventory().getItemInMainHand().equals(player.getInventory().getItem(0));
    }

    @Override
    public void setItemInInventory() throws ImplementationException {
        var p = Bukkit.getPlayer(getId());
        if (p == null)
            throw new PlayerNotFoundException(getId());
        if (item != null)
            p.getInventory().setItem(0, ConvertUtil.toItemStack(item.toMenuItem()));
        else
            p.getInventory().setItem(0, new ItemStack(Material.AIR));
    }

    @Override
    public void showSkillCheck(SkillCheck skillCheck) {
        super.showSkillCheck(skillCheck);
        SpigotSkillCheck sc = (SpigotSkillCheck) skillCheck;
        sc.start();
    }

    @Override
    protected boolean isHoldingItem() throws ImplementationException {
        if (getItem().isEmpty()) return false;
        Player p = Bukkit.getPlayer(getId());
        if (p == null)
            throw new PlayerNotFoundException(getId());
        return p.getInventory().getItemInMainHand().equals(p.getInventory().getItem(0));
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
    protected void updatePerkItems() throws ImplementationException {
        PlayerUtil.updatePerkItems(this);
    }

    @Override
    public void cleanUp() {
        super.cleanUp();
        ((HealthImpl) getHealth()).cleanUp();
        setHealth(new SpigotHealth(this, plugin));
    }
}
