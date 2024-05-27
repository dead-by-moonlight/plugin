package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.interfaces.game.menu.Menu;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuClickArgs;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuItem;

import java.util.*;
import java.util.function.Consumer;

public class MenuImpl implements Menu {
    private final UUID id;
    private final int size;
    private final String title;
    private final MenuItem[] menuItems;
    private boolean changed = true;
    private Consumer<MenuClickArgs> clickHandler;

    public MenuImpl(int size, String title) {
        this.size = size;
        this.title = title;
        this.id = UUID.randomUUID();
        this.menuItems = new MenuItem[size];
    }

    public boolean isChanged() {
        return changed;
    }

    public void resetChanged() {
        changed = false;
        Arrays.stream(menuItems)
                .filter(Objects::nonNull)
                .forEach(i -> ((MenuItemImpl) i).resetChanged());
    }

    void itemChanged(MenuItemImpl menuItemImpl) {
        boolean inThisMenu = Arrays.stream(this.menuItems).anyMatch(i -> i == menuItemImpl);
        if (inThisMenu) {
            changed = true;
        }
    }

    public UUID getId() {
        return id;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public MenuItem getMenuItem(int position) {
        return menuItems[position];
    }

    @Override
    public void setMenuItem(int position, MenuItem menuItem) {
        if (this.menuItems[position] != null)
            ((MenuItemImpl) this.menuItems[position]).setMenu(null);
        this.menuItems[position] = menuItem;
        if (menuItem != null)
            ((MenuItemImpl) menuItem).setMenu(this);
        changed = true;
    }

    @Override
    public void clear() {
        for (int i = 0; i < menuItems.length; i++) {
            setMenuItem(i, null);
        }
    }

    @Override
    public Optional<Consumer<MenuClickArgs>> getMenuClickHandler() {
        return Optional.ofNullable(clickHandler);
    }

    @Override
    public void setMenuClickHandler(Consumer<MenuClickArgs> clickHandler) {
        this.clickHandler = clickHandler;
    }

    @Override
    public Iterator<MenuItem> iterator() {
        return Arrays.stream(menuItems).iterator();
    }

    @Override
    public void forEach(Consumer<? super MenuItem> action) {
        Arrays.stream(menuItems).forEach(action);
    }

    @Override
    public Spliterator<MenuItem> spliterator() {
        return Arrays.stream(menuItems).spliterator();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuImpl menuImplItem)) return false;
        return Objects.equals(id, menuImplItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
