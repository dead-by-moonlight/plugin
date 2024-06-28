package dev.gyongyosi.dbm.plugin.command.test;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.plugin.command.Executable;
import org.bukkit.command.CommandSender;

public class CommandGive implements Executable {
    private final DbmPlayer dbmPlayer;
    private final Class<? extends ItemCore> itemCore;
    private final RarityEnum rarityEnum;

    public CommandGive(DbmPlayer dbmPlayer, String type, String rarity) {
        this.dbmPlayer = dbmPlayer;
        itemCore = DeadByMoonlightApi.getApiInstance().getComponentsOfType(ItemCore.class).stream()
                .filter(c -> c.getSimpleName().equals(type))
                .findFirst().orElseThrow();
        rarityEnum = RarityEnum.valueOf(rarity);
    }

    @Override
    public void execute(CommandSender sender) {
        if (dbmPlayer instanceof Survivor survivor) {
            survivor.setItem((Item<ItemCore>) dbmPlayer.getGame().createItemOfType(itemCore, rarityEnum));
        }
    }
}
