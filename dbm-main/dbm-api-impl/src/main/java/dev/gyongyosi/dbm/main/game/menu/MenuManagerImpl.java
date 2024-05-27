package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuManager;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuProcess;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;

import java.util.Objects;
import java.util.Optional;
import java.util.Stack;

public abstract class MenuManagerImpl implements MenuManager {
    protected final DbmPlayerImpl dbmPlayerImpl;
    protected final Stack<MenuProcess> inventoryStack = new Stack<>();
    protected boolean requestedRemoval = false;
    protected boolean requestedAdding = false;

    protected MenuManagerImpl(DbmPlayerImpl dbmPlayerImpl) {
        this.dbmPlayerImpl = dbmPlayerImpl;
    }

    @Override
    public void addProcess(MenuProcess menuProcess) {
        Objects.requireNonNull(menuProcess);
        if (requestedAdding)
            return;
        requestedAdding = true;
        inventoryStack.push(menuProcess);
        showTopMenu();
        requestedAdding = false;
    }

    @Override
    public void removeProcess(MenuProcess menuProcess) {
        Objects.requireNonNull(menuProcess);
        if (requestedRemoval)
            return;
        requestedRemoval = true;
        int distance = inventoryStack.search(menuProcess);
        if (distance == -1) {
            requestedRemoval = false;
            return;
        }
        if (distance == 1) {
            inventoryStack.pop();
            showTopMenu();
        } else
            inventoryStack.remove(menuProcess);
        requestedRemoval = false;
    }

    @Override
    public void removeAllProcesses() {
        if (inventoryStack.isEmpty())
            return;
        requestedRemoval = true;
        while (!inventoryStack.empty()) {
            var process = inventoryStack.pop();
            process.getStopConsumer().accept(dbmPlayerImpl);
        }
        requestedRemoval = false;
        showTopMenu();
    }

    @Override
    public Optional<MenuProcess> getTopProcess() {
        if (!inventoryStack.empty()) {
            return Optional.of(inventoryStack.peek());
        } else
            return Optional.empty();
    }

    protected abstract void showTopMenu();


}
