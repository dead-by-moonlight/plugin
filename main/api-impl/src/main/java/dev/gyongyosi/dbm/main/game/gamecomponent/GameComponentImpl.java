package dev.gyongyosi.dbm.main.game.gamecomponent;

import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponent;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.main.ComponentImpl;

public class GameComponentImpl<T extends GameComponentCore> extends ComponentImpl<T> implements GameComponent<T> {
    public GameComponentImpl(Class<T> clazz) {
        super(clazz);
    }

    @Override
    public GameComponentConfig getConfig() {
        return (GameComponentConfig) super.getConfig();
    }
}
