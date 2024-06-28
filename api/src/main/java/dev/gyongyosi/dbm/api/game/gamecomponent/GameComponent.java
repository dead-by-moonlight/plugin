package dev.gyongyosi.dbm.api.game.gamecomponent;

import dev.gyongyosi.dbm.api.config.GameComponentConfig;

public interface GameComponent<T extends GameComponentCore> {
    T getCore();

    GameComponentConfig getConfig();
}
