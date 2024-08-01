package dev.gyongyosi.dbm.spigot.game.player.menu;

import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuManagerImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Objects;

public class SpigotMenuManager extends MenuManagerImpl {

    private final dev.gyongyosi.dbm.spigot.game.SpigotGame game;

    public SpigotMenuManager(DbmPlayerImpl dbmPlayerImpl) {
        super(dbmPlayerImpl);
        game = (SpigotGame) dbmPlayerImpl.getGame();
    }

    public void closeInventory() {
        if (inventoryStack.isEmpty()) {
            return;
        }
        if (!requestedAdding && !requestedRemoval) {
            var process = inventoryStack.pop();
            process.getStopConsumer().accept(dbmPlayerImpl);
            showTopMenu();
        }
    }

    @Override
    protected void showTopMenu() {
        Player p = Objects.requireNonNull(Bukkit.getPlayer(dbmPlayerImpl.getId()));
        if (!inventoryStack.empty()) {
            var proc = inventoryStack.peek();
            p.openInventory(game.getInventory((MenuImpl) proc.getMenu()));
        } else
            p.closeInventory();
    }
}
