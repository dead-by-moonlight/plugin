package dev.gyongyosi.dbm.api.game.menu;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

import java.util.UUID;
import java.util.function.Consumer;

public interface MenuProcess {
    UUID getId();

    Menu getMenu();

    Consumer<DbmPlayer> getStopConsumer();
}
