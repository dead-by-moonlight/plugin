package dev.gyongyosi.dbm.api.interfaces.game.gamecomponent;

import dev.gyongyosi.dbm.api.config.GameComponentConfig;

public interface GameComponent<T extends GameComponentCore> {
    T getCore();

    GameComponentConfig getConfig();
}
