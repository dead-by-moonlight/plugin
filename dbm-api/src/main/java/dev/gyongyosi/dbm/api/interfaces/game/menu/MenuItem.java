package dev.gyongyosi.dbm.api.interfaces.game.menu;

import dev.gyongyosi.dbm.api.util.menu.MenuItemType;

public interface MenuItem {
    MenuItemType getMenuItemType();

    void setMenuItemType(MenuItemType menuItemType);

    String getTitle();

    void setTitle(String title);

    int getNumber();

    void setNumber(int number);

    boolean isGlowing();

    void setGlowing(boolean isGlowing);
}
