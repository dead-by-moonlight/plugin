package dev.gyongyosi.dbm.api.interfaces.game.menu;

public interface MenuManager {
    void addProcess(MenuProcess menuProcess);

    void removeProcess(MenuProcess menuProcess);

    void removeAllProcesses();

    boolean hasMenuOpen();
}
