package dev.gyongyosi.dbm.main.game.gamecomponent;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponent;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

public class GameComponentImpl<T extends GameComponentCore> extends ComponentImpl implements GameComponent<T> {
    private final T gameComponentCore;

    public GameComponentImpl(Class<T> clazz) {
        super(ApiHolder.getApi().getExtensionOf(clazz).orElseThrow(), ApiHolder.getApi().getConfigOfCore(clazz).orElseThrow());
        this.gameComponentCore = ReflectionHelper.instantiateCore(clazz);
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
