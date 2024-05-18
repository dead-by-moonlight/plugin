package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuItem;
import dev.gyongyosi.dbm.api.util.menu.MenuItemType;

public class MenuItemImpl implements MenuItem {
    private MenuImpl menuImpl;
    private MenuItemType menuItemType;
    private String title;
    private int number = 1;
    private boolean glowing = false;
    private boolean changed = true;

    public MenuItemImpl(MenuItemType menuItemType) {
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
    public MenuItemType getMenuItemType() {
        return menuItemType;
    }

    @Override
    public void setMenuItemType(MenuItemType menuItemType) {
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
    public int getNumber() {
        return number;
    }

    @Override
    public void setNumber(int number) {
        this.number = number;
        changed();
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
