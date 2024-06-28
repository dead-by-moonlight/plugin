package dev.gyongyosi.dbm.api.game.menu;

public interface MenuItem {
    MenuItemType getMenuItemType();

    void setMenuItemType(MenuItemType menuItemType);

    String getTitle();

    void setTitle(String title);

    String getDescription();

    void setDescription(String description);

    int getNumber();

    void setNumber(int number);

    double getProgress();

    void setProgress(double progress);

    boolean isGlowing();

    void setGlowing(boolean isGlowing);
}
