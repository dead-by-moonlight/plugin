package dev.gyongyosi.dbm.plugin.game.player;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.util.Message;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.game.player.AuraImpl;
import dev.gyongyosi.dbm.main.game.player.Survivor;
import dev.gyongyosi.dbm.main.util.GameStartTypeEnum;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.timer.BukkitTimer;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Objects;
import java.util.UUID;

public class SpigotSurvivor extends Survivor {
    private final String displayName;
    private final PlayerInventory inventory;
    public SpigotSurvivor(DbmPlugin dbmPlugin, UUID uuid, Game game) {
        super(uuid, game, new AuraImpl(), new SpigotHealth(new BukkitTimer(dbmPlugin, 40), new BukkitTimer(dbmPlugin, 0, 5)), new BukkitTimer(dbmPlugin, 40));
        this.displayName = Objects.requireNonNull(Bukkit.getPlayer(getId())).getDisplayName();
        this.inventory = Bukkit.getPlayer(uuid).getInventory();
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

    // TODO
    @Override
    public boolean isHoldingItem() {
        return false;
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
