package dev.gyongyosi.dbm.api.interfaces.game.item;

import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuItem;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.RarityEnum;

import java.util.Map;
import java.util.Optional;

public interface Item<T extends ItemCore> {
    ItemConfig getConfig();
    T getCore();
    Map<String, Object> getValues();

    RarityEnum getRarity();

    String getItemMaterial();
    String getItemName();
    String getItemDescription();

    double getDurability();

    boolean isUsable();

    void decreaseDurability(Event event);

    Optional<Survivor> getHolder();

    MenuItem toMenuItem();
}
