package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.interfaces.game.Item;

public class ItemWrapper implements ComponentWrapper {

    private final ComponentOwner owner;
    private final Item item;
    private final ItemConfig config;

    public ItemWrapper(ComponentOwner owner, Item item) {
        this.owner = owner;
        this.item = item;
        this.config = owner.getItemConfigList().stream().filter(c -> item.getClass().getName().equals(c.getClassPath())).findFirst().orElseThrow();
        item.setConfiguration(config);
    }

    @Override
    public ComponentOwner getOwner() {
        return owner;
    }

    @Override
    public String getId() {
        return config.getClassPath();
    }

    @Override
    public String getDisplayName() {
        return config.getDisplayName();
    }

    @Override
    public String getDescription() {
        return config.getDescription();
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }
}
