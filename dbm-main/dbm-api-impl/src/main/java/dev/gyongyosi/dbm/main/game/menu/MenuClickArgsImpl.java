package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.interfaces.game.menu.ClickType;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuClickArgs;

public class MenuClickArgsImpl implements MenuClickArgs {

    private final int position;
    private final ClickType clickType;

    public MenuClickArgsImpl(int position, ClickType clickType) {
        this.position = position;
        this.clickType = clickType;
    }

    @Override
    public int getPosition() {
        return position;
    }

    @Override
    public ClickType getClickType() {
        return clickType;
    }
}
