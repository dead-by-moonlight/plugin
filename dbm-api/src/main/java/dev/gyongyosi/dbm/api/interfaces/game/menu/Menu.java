package dev.gyongyosi.dbm.api.interfaces.game.menu;

import java.util.Optional;
import java.util.function.Consumer;

public interface Menu extends Iterable<MenuItem> {
    int getSize();

    String getTitle();

    MenuItem getMenuItem(int position);
    void setMenuItem(int position, MenuItem menuItem);

    void clear();

    Optional<Consumer<MenuClickArgs>> getMenuClickHandler();

    void setMenuClickHandler(Consumer<MenuClickArgs> clickHandler);
}
