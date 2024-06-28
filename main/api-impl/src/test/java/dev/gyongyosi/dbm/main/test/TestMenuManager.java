package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.main.game.menu.MenuManagerImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;

public class TestMenuManager extends MenuManagerImpl {
    public TestMenuManager(DbmPlayerImpl dbmPlayerImpl) {
        super(dbmPlayerImpl);
    }

    @Override
    protected void showTopMenu() {
        if (!inventoryStack.empty()) {
            var proc = inventoryStack.peek();
            System.out.println(proc.getMenu().getTitle());
        } else
            System.out.println("No menu visible.");
    }
}
