package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.main.ComponentImpl;

public class ItemImpl<T extends ItemCore> extends ComponentImpl implements Item<T> {

    private final ComponentOwner owner;
    private final T itemCore;
    private final ItemConfig config;
    private double durability; //TODO

    public ItemImpl(ComponentOwner owner, T itemCore) {
        super(owner, owner.getItemConfigList().stream().filter(c -> itemCore.getClass().getName().equals(c.getClassPath())).findFirst().orElseThrow());
        this.owner = owner;
        this.itemCore = itemCore;
        this.config = (ItemConfig) super.getConfig();
    }

    @Override
    public T getCore() {
        return itemCore;
    }

    @Override
    public double getDurability() {
        return durability;
    }

    @Override
    public ItemConfig getConfig() {
        return config;
    }
}
