package dev.gyongyosi.dbm.spigot.game.player;

import dev.gyongyosi.dbm.api.Component;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.Objects;

public class PlayerUtil {

    private PlayerUtil() {

    }

    public static void updatePerkItems(DbmPlayerImpl dbmPlayer) throws ImplementationException {
        var player = Bukkit.getPlayer(dbmPlayer.getId());
        if (player == null)
            throw new PlayerNotFoundException(dbmPlayer.getId());
        var iterator = dbmPlayer.getPerks().stream().sorted(Comparator.comparing(Component::getDisplayName)).iterator();
        for (int i = 3; i < 7 && iterator.hasNext(); i++) {
            player.getInventory().setItem(i, SpigotConverter.getInstance().getPerkItem(iterator.next()));
        }
        for (int i = 3 + dbmPlayer.getPerks().size(); i < 7; i++) {
            ItemStack emptySlot = new ItemStack(Material.BOOK);
            var im = Objects.requireNonNull(emptySlot.getItemMeta());
            im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_EMPTYSLOT));
            emptySlot.setItemMeta(im);
            player.getInventory().setItem(i, emptySlot);
        }
    }

    public static void setBoost(DbmPlugin plugin, DbmPlayer player, double boost) {
        Player p = Objects.requireNonNull(Bukkit.getPlayer(player.getId()));
        if (boost == 0) {
            p.getInventory().setBoots(null);
        } else {
            var leatherBoots = new ItemStack(Material.LEATHER_BOOTS);
            var itemMeta = Bukkit.getItemFactory().getItemMeta(Material.LEATHER_BOOTS);
            var modifier = new AttributeModifier(plugin.getSpeedBootsKey(), boost, AttributeModifier.Operation.MULTIPLY_SCALAR_1, EquipmentSlotGroup.FEET);
            itemMeta.addAttributeModifier(Attribute.MOVEMENT_SPEED, modifier);
            leatherBoots.setItemMeta(itemMeta);
            p.getInventory().setBoots(leatherBoots);
        }
    }
}
