package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuItem;
import dev.gyongyosi.dbm.api.game.menu.MenuItemType;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.ItemAboutToBreakEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetItemUsageEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;

public class ItemImpl<T extends ItemCore> extends ComponentImpl implements Item<T> {

    private final T itemCore;
    private final ItemConfig config;
    private final RarityEnum rarity;
    private final Map<String, Object> values;
    private final Number maxDurability;
    private final Trial trial;

    private Number durability;
    private boolean usable = true;

    private Survivor holder;

    ItemImpl(Class<T> clazz, RarityEnum rarity, Map<String, Object> values, Trial trial) {
        super(ApiHolder.getApi().getExtensionOf(clazz).orElseThrow(), ApiHolder.getApi().getConfigOfCore(clazz).orElseThrow());
        this.itemCore = ReflectionHelper.instantiateCore(clazz);
        this.trial = trial;
        this.config = (ItemConfig) super.getConfig();
        this.rarity = rarity;
        this.values = Collections.unmodifiableMap(values);
        var duraObj = values.get("durability");
        if (duraObj instanceof Number n)
            durability = n;
        else
            throw new IllegalArgumentException("The type of durability is not Number.");
        this.maxDurability = durability;
    }

    @Override
    public final ItemConfig getConfig() {
        return config;
    }

    @Override
    public final T getCore() {
        return itemCore;
    }

    @Override
    public final Map<String, Object> getValues() {
        return values;
    }

    @Override
    public final RarityEnum getRarity() {
        return rarity;
    }

    @Override
    public String getItemMaterial() {
        return (String) values.get("material");
    }

    @Override
    public final String getItemName() {
        return LanguageManager.getInstance().getString(config.getConfigName() + "." + rarity.toString().toLowerCase() + ".name", "Unnamed Item");
    }

    @Override
    public final String getItemDescription() {
        return LanguageManager.getInstance().getString(config.getConfigName() + "." + rarity.toString().toLowerCase() + ".description", "An Item shrouded in mystery.");
    }

    @Override
    public final double getDurability() {
        return durability.doubleValue();
    }

    @Override
    public boolean isUsable() {
        return usable;
    }

    @Override
    public final void decreaseDurability(Event event) {
        var e = new GetItemUsageEventImpl(holder, this, event);
        holder.getTrial().runEvent(e);
        setDurability(durability.doubleValue() - e.calculateResult());
        try {
            ((SurvivorImpl) holder).setItemInInventory();
        } catch (ImplementationException e1) {
            getExtension().getLogger().log(Level.WARNING, "There was an error while setting the Item in the Player's Inventory.", e);
        }
    }

    @Override
    public Optional<Survivor> getHolder() {
        return Optional.ofNullable(holder);
    }

    public final void setHolder(Survivor survivor) {
        this.holder = survivor;
    }

    public final void setDurability(double durability) {
        if (usable) {
            if (durability <= 0) {
                ItemAboutToBreakEventImpl e = new ItemAboutToBreakEventImpl(trial, this);
                trial.runEvent(e);
                if (!e.isCancelled()) {
                    this.durability = durability;
                    usable = false;
                }
            } else {
                this.durability = durability;
            }
        }
    }

    @Override
    public MenuItem toMenuItem() {
        var menuItem = new MenuItemImpl(MenuItemType.valueOf(getItemMaterial()));
        menuItem.setTitle(getItemName());
        menuItem.setDescription(getItemDescription());
        if (getRarity() == RarityEnum.ULTRA_RARE)
            menuItem.setGlowing(true);
        menuItem.setProgress(durability.doubleValue() / maxDurability.doubleValue());
        return menuItem;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemImpl<?> item)) return false;
        return Double.compare(durability.doubleValue(), item.durability.doubleValue()) == 0 && Objects.equals(itemCore, item.itemCore) && Objects.equals(config, item.config) && rarity == item.rarity && Objects.equals(values, item.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemCore, config, rarity, values, durability);
    }
}
