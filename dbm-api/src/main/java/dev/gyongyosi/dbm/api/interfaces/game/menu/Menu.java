package dev.gyongyosi.dbm.api.interfaces.game.menu;

public interface Menu extends Iterable<MenuItem> {
    int getSize();

    String getTitle();

    MenuItem getMenuItem(int position);

    void setMenuItem(int position, MenuItem menuItem);

    void clear();
}
