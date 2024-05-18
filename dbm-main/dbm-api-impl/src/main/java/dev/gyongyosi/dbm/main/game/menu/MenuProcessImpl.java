package dev.gyongyosi.dbm.main.game.menu;

import dev.gyongyosi.dbm.api.interfaces.game.menu.Menu;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;

import java.util.UUID;
import java.util.function.Consumer;

public class MenuProcessImpl implements MenuProcess {
    private final Menu menu;
    private final Consumer<DbmPlayer> stopConsumer;
    private final UUID id;

    public MenuProcessImpl(Menu menu, Consumer<DbmPlayer> stopConsumer) {
        this.menu = menu;
        this.stopConsumer = stopConsumer;
        this.id = UUID.randomUUID();
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public Menu getMenu() {
        return menu;
    }

    @Override
    public Consumer<DbmPlayer> getStopConsumer() {
        return stopConsumer;
    }


}
