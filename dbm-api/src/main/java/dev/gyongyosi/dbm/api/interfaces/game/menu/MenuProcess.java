package dev.gyongyosi.dbm.api.interfaces.game.menu;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;

import java.util.UUID;
import java.util.function.Consumer;

public interface MenuProcess {
    UUID getId();

    Menu getMenu();

    Consumer<DbmPlayer> getStopConsumer();
}
