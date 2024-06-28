package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.plugin.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public class PlayerUtil {
    private PlayerUtil() {

    }

    public static void updatePerkItems(DbmPlayerImpl dbmPlayer) throws ImplementationException {
        var player = Bukkit.getPlayer(dbmPlayer.getId());
        if (player == null)
            throw new PlayerNotFoundException(dbmPlayer.getId());
        var iterator = dbmPlayer.getPerks().iterator();
        for (int i = 3; i < 7 && iterator.hasNext(); i++) {
            player.getInventory().setItem(i, ConvertUtil.getPerkItem(iterator.next()));
        }
        for (int i = 3 + dbmPlayer.getPerks().size(); i < 7; i++) {
            ItemStack emptySlot = new ItemStack(Material.BOOK);
            var im = Objects.requireNonNull(emptySlot.getItemMeta());
            im.setDisplayName(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_EMPTYSLOT));
            emptySlot.setItemMeta(im);
            player.getInventory().setItem(i, emptySlot);
        }
    }
}
