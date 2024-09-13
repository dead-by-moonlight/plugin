package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.game.menu.MenuItem;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;

public class MenuItemImpl implements MenuItem {
    private MenuImpl menuImpl;
    private MenuItemTypeEnum menuItemType;
    private String title;
    private String description;
    private int number = 1;
    private double progress = 1;
    private boolean glowing = false;
    private boolean changed = true;

    public MenuItemImpl(MenuItemTypeEnum menuItemType) {
        this.menuItemType = menuItemType;
    }

    void setMenu(MenuImpl menuImpl) {
        if (this.menuImpl == null || menuImpl == null)
            this.menuImpl = menuImpl;
        else
            throw new IllegalStateException("A MenuItem can only belong to one Menu.");
        changed();
    }

    void resetChanged() {
        changed = false;
    }

    private void changed() {
        changed = true;
        if (menuImpl != null)
            menuImpl.itemChanged(this);
    }

    public boolean isChanged() {
        return changed;
    }

    @Override
    public MenuItemTypeEnum getMenuItemType() {
        return menuItemType;
    }

    @Override
    public void setMenuItemType(MenuItemTypeEnum menuItemType) {
        this.menuItemType = menuItemType;
        changed();
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
        changed();
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public int getNumber() {
        return number;
    }

    @Override
    public void setNumber(int number) {
        this.number = number;
        changed();
    }

    @Override
    public double getProgress() {
        return progress;
    }

    @Override
    public void setProgress(double progress) {
        if (progress > 1 || progress < 0)
            throw new IllegalArgumentException("Progress must be between 0 and 1");
        this.progress = progress;
    }

    @Override
    public boolean isGlowing() {
        return glowing;
    }

    @Override
    public void setGlowing(boolean glowing) {
        this.glowing = glowing;
        changed();
    }
}
