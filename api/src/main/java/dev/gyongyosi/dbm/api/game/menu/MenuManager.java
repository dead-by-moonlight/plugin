package dev.gyongyosi.dbm.api.game.menu;

import java.util.Optional;

public interface MenuManager {
    void addProcess(MenuProcess menuProcess);

    void removeProcess(MenuProcess menuProcess);

    void removeAllProcesses();


    Optional<MenuProcess> getTopProcess();

    default boolean hasMenuOpen() {
        return getTopProcess().isPresent();
    }
}
