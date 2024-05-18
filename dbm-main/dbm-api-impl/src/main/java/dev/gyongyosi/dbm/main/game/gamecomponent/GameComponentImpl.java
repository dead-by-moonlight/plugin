package dev.gyongyosi.dbm.main.game.gamecomponent;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.main.ComponentImpl;

public class GameComponentImpl<T extends GameComponentCore> extends ComponentImpl implements GameComponent<T> {
    private final T gameComponentCore;

    public GameComponentImpl(ComponentOwner owner, GameComponentConfig config, T gameComponentCore) {
        super(owner, config);
        this.gameComponentCore = gameComponentCore;
    }

    @Override
    public T getCore() {
        return gameComponentCore;
    }

    @Override
    public GameComponentConfig getConfig() {
        return (GameComponentConfig) super.getConfig();
    }
}
