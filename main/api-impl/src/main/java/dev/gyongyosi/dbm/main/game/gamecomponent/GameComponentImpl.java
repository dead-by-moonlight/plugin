package dev.gyongyosi.dbm.main.game.gamecomponent;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponent;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.main.ComponentImpl;

public class GameComponentImpl<T extends GameComponentCore> extends ComponentImpl implements GameComponent<T> {
    private final T gameComponentCore;

    public GameComponentImpl(Class<T> clazz) {
        super(DeadByMoonlightApi.getApiInstance().getOwnerOf(clazz).orElseThrow(), DeadByMoonlightApi.getApiInstance().getConfigOfCore(clazz).orElseThrow());
        this.gameComponentCore = DeadByMoonlightApi.getApiInstance().instantiateCore(clazz);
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
